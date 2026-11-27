<?php
namespace App\Http\Controllers\Web\Admin;
use App\Models\JobPost;
use Illuminate\Http\Request;
class JobController
{
    public function index(Request $r)
    {
        $v = $r->validate([
            "q" => "nullable|string|max:150",
            "status" => "nullable|in:open,closed",
        ]);
        $jobs = JobPost::with("company:id,name")
            ->withCount("applications")
            ->when(
                $v["q"] ?? null,
                fn($q, $s) => $q->search(["title"], $s),
            )
            ->when(
                $v["status"] ?? null,
                fn($q, $s) => $q->where("is_active", $s === "open"),
            )
            ->orderByDesc("id")
            ->paginate(30)
            ->withQueryString();
        return view("admin.jobs", ["jobs" => $jobs]);
    }
    public function toggle(JobPost $job)
    {
        $job->update(["is_active" => !$job->is_active]);
        return back()->with(
            "status",
            ($job->is_active ? "Đã mở lại: " : "Đã đóng: ") . $job->title,
        );
    }
}
