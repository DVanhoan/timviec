<?php
namespace App\Http\Controllers\Api;
use App\Models\{JobPost, Resume, UserNotification};
use App\Services\{AiClient, ApplicationService};
use Illuminate\Http\Request;
use Illuminate\Support\Facades\DB;
class JobController
{
    /** Upper bound on jobs scored per request (keeps latency bounded) and on results returned. */
    private const RECOMMEND_POOL = 500;
    private const RECOMMEND_LIMIT = 30;
    public function index(Request $r)
    {
        $v = $r->validate([
            "q" => "nullable|string|max:150",
            "location" => "nullable|string|max:150",
            "employment_type" => "nullable|string|max:30",
            "workplace" => "nullable|in:on_site,hybrid,remote",
            "category" => "nullable|string|max:80",
            "level" => "nullable|string|max:80",
            "company_id" => "nullable|integer",
            "salary_min" => "nullable|integer|min:0",
            "salary_max" => "nullable|integer|min:0",
            "experience_max" => "nullable|numeric|min:0|max:60",
            "posted_days" => "nullable|integer|between:1,365",
            "per_page" => "nullable|integer|between:1,50",
        ]);
        $query = JobPost::with("company:id,name,location")->open();
        if (!empty($v["q"])) {
            $query->search(["title", "description"], $v["q"]);
        }
        if (!empty($v["location"])) {
            $query->search(["location"], $v["location"]);
        }
        foreach (
            ["employment_type", "workplace", "category", "level", "company_id"]
            as $key
        ) {
            if (!empty($v[$key])) {
                $query->where($key, $v[$key]);
            }
        }
        if (isset($v["salary_min"])) {
            $query->where("salary_max", ">=", $v["salary_min"]);
        }
        if (isset($v["salary_max"])) {
            $query->where("salary_min", "<=", $v["salary_max"]);
        }
        if (isset($v["experience_max"])) {
            $query->where("experience_years", "<=", $v["experience_max"]);
        }
        if (isset($v["posted_days"])) {
            $query->where(
                "created_at",
                ">=",
                now()->subDays($v["posted_days"]),
            );
        }
        $result = $query
            ->orderByDesc("id")
            ->paginate($v["per_page"] ?? 20)
            ->withQueryString();
        $saved = DB::table("saved_jobs")
            ->where("user_id", $r->user()->id)
            ->pluck("job_post_id");
        $result
            ->getCollection()
            ->each(
                fn($j) => $j->setAttribute("saved", $saved->contains($j->id)),
            );
        return $result;
    }
    public function show(Request $r, JobPost $job)
    {
        abort_unless($job->isOpen(), 404);
        $job->load("company");
        $job->setAttribute(
            "saved",
            DB::table("saved_jobs")
                ->where([
                    "user_id" => $r->user()->id,
                    "job_post_id" => $job->id,
                ])
                ->exists(),
        );
        $job->setAttribute(
            "application_id",
            \App\Models\Application::where("user_id", $r->user()->id)
                ->where("job_post_id", $job->id)
                ->value("id"),
        );
        return $job;
    }
    public static function selectedResume(Request $r): Resume
    {
        $cv = Resume::where("id", $r->user()->selected_resume_id)
            ->where("user_id", $r->user()->id)
            ->where("status", "ready")
            ->first();
        abort_unless($cv, 422, "Hãy chọn CV đã phân tích");
        return $cv;
    }
    public function match(Request $r, JobPost $job, ApplicationService $apps)
    {
        abort_unless($job->isOpen(), 404);
        return $apps->score(self::selectedResume($r), $job);
    }
    public function recommend(
        Request $r,
        AiClient $ai,
        ApplicationService $apps,
    ) {
        $cv = self::selectedResume($r);
        $profile = $apps->candidateProfile($cv);
        // RB-04: score every open job, not just the newest ones. The AI service takes
        // 50 jobs per call, so score in batches and keep the best matches.
        $jobs = JobPost::with("company:id,name")
            ->open()
            ->latest()
            ->limit(self::RECOMMEND_POOL)
            ->get();
        $matches = $jobs
            ->chunk(50)
            ->flatMap(fn($chunk) => $ai->batch(
                $profile,
                $chunk->map(fn($j) => ApplicationService::jobProfile($j))->values()->all(),
            ))
            ->values();
        // RB-14: preferences add up to 10 ranking points; the match score itself is shown unchanged.
        $prefs = \App\Services\PreferenceService::of($r->user());
        return $jobs
            ->values()
            ->map(fn($job, $i) => [
                "job" => $job,
                "match" => $matches[$i],
                "preference" => \App\Services\PreferenceService::fit($prefs, $job),
            ])
            ->sortByDesc(fn($item) => ($item["match"]["score"] ?? -1) + $item["preference"]["bonus"])
            ->take(self::RECOMMEND_LIMIT)
            ->values();
    }
    public function dashboard(Request $r)
    {
        $active = fn() => JobPost::open();
        return [
            "remote" => $active()->where("workplace", "remote")->count(),
            "full_time" => $active()
                ->where("employment_type", "full_time")
                ->count(),
            "part_time" => $active()
                ->where("employment_type", "part_time")
                ->count(),
            "unread" => UserNotification::where("user_id", $r->user()->id)
                ->whereNull("read_at")
                ->count(),
        ];
    }
}
