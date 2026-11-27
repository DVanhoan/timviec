<?php
namespace App\Http\Controllers\Web\Employer;
use App\Http\Requests\JobRequest;
use App\Jobs\SendJobAlerts;
use App\Models\JobPost;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Gate;
class JobController
{
    public function index(Request $r)
    {
        $v = $r->validate(["status" => "nullable|in:open,closed"]);
        $jobs = DashboardController::company($r)
            ->jobs()
            ->withCount([
                "applications",
                "applications as new_applications_count" => fn($q) => $q->where(
                    "status",
                    "submitted",
                ),
            ])
            ->when(
                $v["status"] ?? null,
                fn($q, $s) => $q->where("is_active", $s === "open"),
            )
            ->orderByDesc("id")
            ->paginate(20)
            ->withQueryString();
        return view("employer.jobs.index", ["jobs" => $jobs]);
    }
    public function create()
    {
        return view("employer.jobs.form", ["job" => new JobPost(["is_active" => true])]);
    }
    public function store(JobRequest $request)
    {
        $job = DashboardController::company($request)
            ->jobs()
            ->create($request->validated());
        SendJobAlerts::dispatch($job->id); // RS-07.3
        return redirect()
            ->route("employer.jobs.applicants", $job)
            ->with("status", "Đã đăng tin.");
    }
    public function edit(JobPost $job)
    {
        Gate::authorize("manage", $job);
        return view("employer.jobs.form", ["job" => $job]);
    }
    public function update(JobRequest $request, JobPost $job)
    {
        Gate::authorize("manage", $job);
        $wasOpen = $job->isOpen();
        $job->update($request->validated());
        if (!$wasOpen && $job->isOpen()) {
            SendJobAlerts::dispatch($job->id);
        }
        return redirect()
            ->route("employer.jobs.index")
            ->with("status", "Đã cập nhật tin.");
    }
    public function toggle(JobPost $job)
    {
        Gate::authorize("manage", $job);
        $job->update(["is_active" => !$job->is_active]);
        if ($job->isOpen()) {
            SendJobAlerts::dispatch($job->id);
        }
        return back()->with(
            "status",
            $job->is_active ? "Đã mở lại tin." : "Đã đóng tin.",
        );
    }
}
