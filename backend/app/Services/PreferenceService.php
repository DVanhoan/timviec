<?php
namespace App\Services;
use App\Models\{JobPost, Resume, User, UserNotification};
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Str;
/**
 * Candidates' job preferences (docs/ba/08-recruitment.md, RS-07): a ranking bonus
 * for recommendations (RB-14) and alerts for new matching jobs (RB-15).
 */
class PreferenceService
{
    public const DEFAULTS = [
        "roles" => [],
        "locations" => [],
        "employment_types" => [],
        "workplaces" => [],
        "salary_min" => null, // triệu VND / tháng
        "alert" => false,
    ];
    /** Score at or above which a new job is worth an alert. */
    public const ALERT_MIN_SCORE = 60;
    public function __construct(private AiClient $ai, private ApplicationService $apps) {}

    public static function of(User $u): array
    {
        return array_merge(self::DEFAULTS, $u->job_preferences ?? []);
    }

    private static function fold(?string $s): string
    {
        return Str::lower(Str::ascii((string) $s));
    }

    /** RB-14: up to 10 bonus points, with the reasons shown to the candidate. */
    public static function fit(array $p, JobPost $job): array
    {
        $bonus = 0;
        $reasons = [];
        $title = self::fold($job->title);
        if ($p["roles"] && collect($p["roles"])->contains(fn($r) => str_contains($title, self::fold($r)))) {
            [$bonus, $reasons[]] = [$bonus + 4, "đúng vị trí mong muốn"];
        }
        $location = self::fold($job->location);
        if ($p["locations"] && collect($p["locations"])->contains(fn($l) => str_contains($location, self::fold($l)))) {
            [$bonus, $reasons[]] = [$bonus + 2, "đúng nơi làm"];
        }
        if ($p["employment_types"] && in_array($job->employment_type, $p["employment_types"], true)) {
            [$bonus, $reasons[]] = [$bonus + 1, "đúng hình thức"];
        }
        if ($p["workplaces"] && in_array($job->workplace, $p["workplaces"], true)) {
            [$bonus, $reasons[]] = [$bonus + 1, "đúng nơi làm việc"];
        }
        if ($p["salary_min"] && $job->currency === "VND" && $job->salary_max >= $p["salary_min"] * 1_000_000) {
            [$bonus, $reasons[]] = [$bonus + 2, "lương đạt mong muốn"];
        }
        return ["bonus" => $bonus, "reasons" => $reasons];
    }

    /** RB-15: role and location (when set) must match for an alert. */
    private static function wants(array $p, JobPost $job): bool
    {
        $title = self::fold($job->title);
        $location = self::fold($job->location);
        return (!$p["roles"] || collect($p["roles"])->contains(fn($r) => str_contains($title, self::fold($r))))
            && (!$p["locations"] || collect($p["locations"])->contains(fn($l) => str_contains($location, self::fold($l))))
            && (!$p["employment_types"] || in_array($job->employment_type, $p["employment_types"], true));
    }

    /** Notifies candidates who asked for alerts and fit this new or reopened job. Returns how many were notified. */
    public function alertFor(JobPost $job): int
    {
        if (!$job->isOpen()) {
            return 0;
        }
        $already = DB::table("job_alerts")->where("job_post_id", $job->id)->pluck("user_id")->all();
        $rows = User::where("role", "candidate")->where("is_active", true)
            ->where("job_preferences->alert", true)
            ->whereNotIn("id", $already)
            ->get()
            ->filter(fn($u) => self::wants(self::of($u), $job))
            ->map(fn($u) => ["user" => $u, "resume" => TalentService::resumeFor($u)])
            ->filter(fn($r) => $r["resume"])
            ->values();
        if ($rows->isEmpty()) {
            return 0;
        }
        $profile = ApplicationService::jobProfile($job);
        $scores = $rows->chunk(50)->flatMap(fn($chunk) => $this->ai->candidates(
            $profile,
            $chunk->map(fn($r) => $this->apps->candidateProfile($r["resume"]))->values()->all(),
        ))->values();
        $sent = 0;
        foreach ($rows as $i => $r) {
            $score = $scores[$i]["score"] ?? null;
            if ($score === null || $score < self::ALERT_MIN_SCORE) {
                continue;
            }
            $inserted = DB::table("job_alerts")->insertOrIgnore([
                "user_id" => $r["user"]->id,
                "job_post_id" => $job->id,
                "score" => $score,
                "created_at" => now(),
            ]);
            if ($inserted) {
                UserNotification::deliver(
                    $r["user"]->id,
                    "Việc mới phù hợp",
                    $job->title . " · " . ($job->company?->name ?? "") . " · khớp " . round($score) . "/100",
                    "job",
                    $job->id,
                );
                $sent++;
            }
        }
        return $sent;
    }
}
