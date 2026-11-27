<?php
namespace App\Http\Controllers\Web\Employer;
use App\Models\{Application, JobPost, ProfileEntry};
use App\Services\{ApplicationService, ConversationService, ResumeAccess};
use Illuminate\Http\Request;
use Illuminate\Support\Facades\{Gate, Storage};
class ApplicantController
{
    public function index(Request $r, JobPost $job)
    {
        Gate::authorize("manage", $job);
        $v = $r->validate([
            "status" =>
                "nullable|in:" .
                implode(",", array_keys(ApplicationService::LABELS)),
            "sort" => "nullable|in:score,newest",
        ]);
        $applications = Application::with(
            "user:id,name,email,location",
            "resume:id,filename,status",
        )
            ->where("job_post_id", $job->id)
            ->when(
                $v["status"] ?? null,
                fn($q, $s) => $q->where("status", $s),
            )
            ->latest()
            ->get();
        if (($v["sort"] ?? "score") === "score") {
            $applications = $applications
                ->sortByDesc(fn($a) => $a->analysis_snapshot["score"] ?? -1)
                ->values();
        }
        return view("employer.applicants.index", [
            "job" => $job,
            "applications" => $applications,
        ]);
    }
    public function show(Application $application)
    {
        Gate::authorize("review", $application);
        $application->load("job", "user", "resume", "interviewSession");
        return view("employer.applicants.show", [
            "application" => $application,
            "entries" => ProfileEntry::where(
                "user_id",
                $application->user_id,
            )->get(),
        ]);
    }
    public function review(
        Request $r,
        Application $application,
        ApplicationService $apps,
    ) {
        Gate::authorize("review", $application);
        $v = $r->validate([
            "status" => "required|in:reviewing,shortlisted,rejected,hired",
        ]);
        if (
            !in_array(
                $v["status"],
                ApplicationService::nextStatuses($application->status),
                true,
            )
        ) {
            return back()->withErrors([
                "status" => "Không thể chuyển trạng thái này.",
            ]);
        }
        $apps->review($application, $v["status"]);
        return back()->with(
            "status",
            "Đã chuyển sang: " . ApplicationService::label($v["status"]),
        );
    }
    public function download(
        Request $r,
        Application $application,
        ResumeAccess $access,
    ) {
        Gate::authorize("review", $application);
        $resume = $application->resume;
        abort_unless($resume && $access->canDownload($r->user(), $resume), 403);
        return Storage::disk("local")->download(
            $resume->path,
            $resume->filename,
        );
    }
    public function message(
        Request $r,
        Application $application,
        ConversationService $chats,
    ) {
        Gate::authorize("review", $application);
        $c = $chats->start($r->user(), $application->user);
        return redirect()->route("employer.conversations.show", $c->id);
    }
    /** Schedule or reschedule an interview (RS-14). */
    public function schedule(Request $r, Application $application, ApplicationService $apps)
    {
        Gate::authorize("review", $application);
        $v = $r->validate([
            "interview_at" => "required|date_format:Y-m-d\TH:i",
            "interview_mode" => "required|in:" . implode(",", array_keys(ApplicationService::INTERVIEW_MODES)),
            "interview_location" => "required|string|max:300",
            "interview_note" => "nullable|string|max:2000",
        ]);
        // The employer types Vietnam time; store UTC.
        $v["interview_at"] = \Illuminate\Support\Carbon::createFromFormat(
            "Y-m-d\TH:i",
            $v["interview_at"],
            config("app.display_timezone"),
        )->utc();
        if (!$v["interview_at"]->isFuture()) {
            return back()->withInput()->withErrors(["interview_at" => "Thời gian phỏng vấn phải ở tương lai."]);
        }
        $rescheduled = $application->status === "interview";
        $apps->scheduleInterview($application, $v);
        return back()->with("status", $rescheduled ? "Đã đổi lịch phỏng vấn và báo cho ứng viên." : "Đã gửi lời mời phỏng vấn tới ứng viên.");
    }
}
