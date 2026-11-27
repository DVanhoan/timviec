<?php
namespace App\Services;
use App\Models\{Application, JobInvitation, JobPost, Resume, User, UserNotification};
use Illuminate\Support\Collection;
use Illuminate\Support\Facades\DB;
/**
 * Talent search: employers rank candidates who opted in against one of their jobs
 * and invite them to apply (docs/ba/08-recruitment.md, RS-13, RB-09..RB-11).
 */
class TalentService
{
    /** Upper bound on candidates scored per request. */
    private const POOL = 300;
    public function __construct(private AiClient $ai, private ApplicationService $apps) {}

    /** The CV used for matching: the one the candidate selected, else their newest analysed CV. */
    public static function resumeFor(User $u): ?Resume
    {
        return Resume::where("user_id", $u->id)->where("status", "ready")
            ->orderByRaw("id = ? desc", [(int) $u->selected_resume_id])
            ->latest("id")
            ->first();
    }

    /** Candidates visible to employers (RB-09). */
    public static function visible()
    {
        return User::where("role", "candidate")
            ->where("is_active", true)
            ->where("discoverable", true)
            ->whereExists(fn($q) => $q->select(DB::raw(1))->from("resumes")
                ->whereColumn("resumes.user_id", "users.id")->where("resumes.status", "ready"));
    }

    /**
     * @return Collection<int, array{user:User, match:array, resume:Resume, application_id:?int, invited_at:mixed}>
     */
    public function rank(JobPost $job, ?string $location = null, ?float $minScore = null): Collection
    {
        $users = self::visible()
            ->when($location, fn($q, $l) => $q->where(fn($w) => $w->whereRaw(
                "REPLACE(REPLACE(location, 'đ', 'd'), 'Đ', 'd') LIKE ?",
                ["%" . addcslashes(str_replace(["đ", "Đ"], "d", $l), "%_\\") . "%"],
            )))
            ->latest("updated_at")
            ->limit(self::POOL)
            ->get();
        $rows = $users->map(fn($u) => ["user" => $u, "resume" => self::resumeFor($u)])->filter(fn($r) => $r["resume"])->values();
        $job_ = ApplicationService::jobProfile($job);
        $matches = $rows->chunk(50)->flatMap(fn($chunk) => $this->ai->candidates(
            $job_,
            $chunk->map(fn($r) => $this->apps->candidateProfile($r["resume"]))->values()->all(),
        ))->values();
        $applied = Application::where("job_post_id", $job->id)->pluck("id", "user_id");
        $invited = JobInvitation::where("job_post_id", $job->id)->pluck("created_at", "user_id");
        return $rows->map(fn($r, $i) => $r + [
            "match" => $matches[$i],
            "application_id" => $applied[$r["user"]->id] ?? null,
            "invited_at" => $invited[$r["user"]->id] ?? null,
        ])
            ->filter(fn($r) => $minScore === null || ($r["match"]["score"] ?? 0) >= $minScore)
            ->sortByDesc(fn($r) => $r["match"]["score"] ?? -1)
            ->values();
    }

    /** RB-11: once per (job, candidate), never to someone who already applied, only to open jobs. */
    public function invite(User $employer, JobPost $job, User $candidate, ?string $message, ConversationService $chats): JobInvitation
    {
        abort_unless($job->isOpen(), 422, "Tin đã đóng hoặc hết hạn, không thể mời ứng tuyển.");
        abort_unless(self::visible()->whereKey($candidate->id)->exists(), 404);
        abort_if(Application::where(["job_post_id" => $job->id, "user_id" => $candidate->id])->exists(), 422, "Ứng viên đã ứng tuyển tin này.");
        abort_if(JobInvitation::where(["job_post_id" => $job->id, "user_id" => $candidate->id])->exists(), 422, "Bạn đã mời ứng viên này cho tin này.");
        $score = $this->ai->candidates(ApplicationService::jobProfile($job), [$this->apps->candidateProfile(self::resumeFor($candidate))])[0]["score"] ?? null;
        $text = trim((string) $message) ?: "Chào bạn, chúng tôi thấy hồ sơ của bạn phù hợp với vị trí {$job->title} và mong bạn ứng tuyển.";
        return DB::transaction(function () use ($employer, $job, $candidate, $text, $score, $chats) {
            $invitation = JobInvitation::create([
                "job_post_id" => $job->id,
                "user_id" => $candidate->id,
                "employer_id" => $employer->id,
                "message" => $text,
                "score" => $score,
            ]);
            // Lets the candidate reply in the existing chat.
            $chats->send($employer, $chats->start($employer, $candidate), "Lời mời ứng tuyển: {$job->title}\n\n$text");
            // Sent last so it is the newest notification: it opens the job post directly.
            UserNotification::deliver(
                $candidate->id,
                "Lời mời ứng tuyển",
                ($job->company?->name ?? "Nhà tuyển dụng") . " mời bạn ứng tuyển " . $job->title,
                "invitation",
                $job->id,
            );
            return $invitation;
        });
    }

    /** Score at or above which employers hear about a newly findable candidate (RB-17). */
    public const ALERT_MIN_SCORE = 70;

    /**
     * RS-15 / RB-17: score a newly findable candidate against every open job and tell
     * each employer once, about their best-matching job. Returns how many were told.
     */
    public function alertEmployers(User $candidate): int
    {
        if (!self::visible()->whereKey($candidate->id)->exists()) {
            return 0;
        }
        $cv = self::resumeFor($candidate);
        $skip = DB::table("talent_alerts")->where("user_id", $candidate->id)->pluck("job_post_id")
            ->merge(Application::where("user_id", $candidate->id)->pluck("job_post_id"));
        $jobs = JobPost::with("company")->open()->whereNotIn("id", $skip)->latest()->limit(500)->get();
        if ($jobs->isEmpty()) {
            return 0;
        }
        $profile = $this->apps->candidateProfile($cv);
        $scores = $jobs->chunk(50)->flatMap(fn($chunk) => $this->ai->batch(
            $profile,
            $chunk->map(fn($j) => ApplicationService::jobProfile($j))->values()->all(),
        ))->values();
        $best = $jobs->values()
            ->map(fn($job, $i) => ["job" => $job, "score" => $scores[$i]["score"] ?? null])
            ->filter(fn($r) => $r["score"] !== null && $r["score"] >= self::ALERT_MIN_SCORE)
            ->sortByDesc("score")
            ->unique(fn($r) => $r["job"]->company->user_id);
        $sent = 0;
        foreach ($best as $r) {
            $inserted = DB::table("talent_alerts")->insertOrIgnore([
                "user_id" => $candidate->id,
                "job_post_id" => $r["job"]->id,
                "score" => $r["score"],
                "created_at" => now(),
            ]);
            if ($inserted) {
                UserNotification::deliver(
                    $r["job"]->company->user_id,
                    "Ứng viên mới phù hợp",
                    $candidate->name . " khớp " . round($r["score"]) . "/100 với " . $r["job"]->title,
                    "talent",
                    $r["job"]->id,
                );
                $sent++;
            }
        }
        return $sent;
    }
}
