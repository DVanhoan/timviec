<?php
namespace App\Http\Controllers\Api;
use App\Models\{Application, JobPost};
use App\Services\ApplicationService;
use Illuminate\Http\Request;
class ApplicationController
{
    public function store(Request $r, JobPost $job, ApplicationService $apps)
    {
        abort_unless($job->isOpen(), 404);
        $v = $r->validate([
            "cover_letter" => "nullable|string|max:5000",
            "interview_session_id" => "nullable|integer",
        ]);
        // RB-16: only the candidate's own, graded practice interview can be attached.
        if (!empty($v["interview_session_id"])) {
            abort_unless(
                \App\Models\InterviewSession::where("id", $v["interview_session_id"])
                    ->where("user_id", $r->user()->id)
                    ->where("status", "evaluated")
                    ->exists(),
                422,
                "Chỉ đính kèm được buổi phỏng vấn thử đã chấm điểm của bạn.",
            );
        }
        $application = $apps->apply(
            $r->user(),
            $job,
            JobController::selectedResume($r),
            $v["cover_letter"] ?? null,
            $v["interview_session_id"] ?? null,
        );
        if (!$application) {
            return response()->json(
                ["message" => "Bạn đã ứng tuyển công việc này."],
                409,
            );
        }
        return response()->json($application, 201);
    }
    public function index(Request $r)
    {
        return Application::with("job.company:id,name")
            ->where("user_id", $r->user()->id)
            ->latest()
            ->get();
    }
    public function show(Request $r, Application $application)
    {
        abort_unless($application->user_id === $r->user()->id, 403);
        return $application->load("job.company", "resume", "interviewSession:id,role,level,overall_score,status");
    }
    /** The candidate accepts or declines the interview invitation (RS-06). */
    public function respondInterview(Request $r, Application $application, ApplicationService $apps)
    {
        abort_unless($application->user_id === $r->user()->id, 403);
        $v = $r->validate(["response" => "required|in:accepted,declined"]);
        return $apps->respondInterview($application, $v["response"])->load("job.company", "resume");
    }
}
