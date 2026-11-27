<?php
namespace App\Services;
use App\Models\{Application, JobPost, Resume, User, UserNotification};
use Illuminate\Support\Facades\DB;
class ApplicationService
{
    // docs/ba/08-recruitment.md, mục 2. "interview" is only entered by scheduling (RS-14).
    public const TRANSITIONS = [
        "submitted" => ["reviewing", "shortlisted", "rejected"],
        "reviewing" => ["shortlisted", "interview", "rejected"],
        "shortlisted" => ["interview", "hired", "rejected"],
        "interview" => ["hired", "rejected"],
    ];
    public const INTERVIEW_MODES = ["online" => "Trực tuyến", "onsite" => "Trực tiếp"];
    public const INTERVIEW_RESPONSES = [
        "pending" => "Chờ xác nhận",
        "accepted" => "Sẽ tham gia",
        "declined" => "Không tham gia",
    ];
    public const LABELS = [
        "submitted" => "Đã nộp",
        "reviewing" => "Đang xem xét",
        "shortlisted" => "Vào danh sách ngắn",
        "interview" => "Mời phỏng vấn",
        "rejected" => "Từ chối",
        "hired" => "Đã tuyển",
    ];
    public function __construct(private AiClient $ai) {}
    public static function label(string $status): string
    {
        return self::LABELS[$status] ?? $status;
    }
    public static function nextStatuses(string $status): array
    {
        return self::TRANSITIONS[$status] ?? [];
    }
    public function candidateProfile(Resume $cv): array
    {
        $user = User::findOrFail($cv->user_id);
        $skills = array_values(
            array_unique(
                array_merge($cv->analysis["skills"] ?? [], $user->skills ?? []),
            ),
        );
        return [
            // The AI service accepts at most 150 skills per profile.
            "skills" => array_slice($skills, 0, 150),
            "experience_years" => $cv->analysis["experience_years"] ?? null,
            // For semantic matching (08-recruitment.md, mục 3).
            "text" => mb_substr(trim(($user->summary ?? "") . "\n" . ($cv->text ?? "")), 0, 6000),
        ];
    }
    public static function jobProfile(JobPost $job): array
    {
        return [
            "skills" => $job->skills,
            "experience_years" => $job->experience_years,
            "text" => mb_substr(trim($job->title . "\n" . $job->description . "\n" . $job->requirements), 0, 6000),
        ];
    }
    public function score(Resume $cv, JobPost $job): array
    {
        return $this->ai->match(
            $this->candidateProfile($cv),
            self::jobProfile($job),
        );
    }
    /** Returns the new application, or null when the user already applied. */
    public function apply(
        User $user,
        JobPost $job,
        Resume $cv,
        ?string $coverLetter,
        ?int $interviewSessionId = null,
    ): ?Application {
        if (
            Application::where("user_id", $user->id)
                ->where("job_post_id", $job->id)
                ->exists()
        ) {
            return null;
        }
        $score = $this->score($cv, $job);
        return DB::transaction(function () use (
            $user,
            $job,
            $cv,
            $coverLetter,
            $score,
            $interviewSessionId,
        ) {
            $locked = JobPost::whereKey($job->id)
                ->lockForUpdate()
                ->firstOrFail();
            abort_unless($locked->isOpen(), 422, "Tin đã đóng hoặc đã hết hạn nộp hồ sơ.");
            $application = Application::firstOrCreate(
                ["user_id" => $user->id, "job_post_id" => $job->id],
                [
                    "resume_id" => $cv->id,
                    "cover_letter" => $coverLetter,
                    "analysis_snapshot" => $score,
                    "interview_session_id" => $interviewSessionId,
                ],
            );
            if (!$application->wasRecentlyCreated) {
                return null;
            }
            UserNotification::deliver(
                $user->id,
                "Đã gửi đơn ứng tuyển",
                $job->title,
                "application",
                $application->id,
            );
            UserNotification::deliver(
                $job->company->user_id,
                "Ứng viên mới",
                $user->name . " ứng tuyển " . $job->title,
                "applicants",
                $job->id,
            );
            return $application;
        });
    }
    public function review(Application $application, string $status): Application
    {
        return DB::transaction(function () use ($application, $status) {
            $a = Application::whereKey($application->id)
                ->lockForUpdate()
                ->firstOrFail();
            abort_unless(
                in_array($status, self::nextStatuses($a->status), true),
                422,
                "Không thể chuyển trạng thái này.",
            );
            $a->update(["status" => $status]);
            UserNotification::deliver(
                $a->user_id,
                "Cập nhật đơn ứng tuyển",
                "Trạng thái: " . self::label($status),
                "application",
                $a->id,
            );
            return $a;
        });
    }
    /**
     * Schedules (or reschedules) an interview: the application moves to "interview",
     * the candidate's answer resets to pending and they are notified (RS-14).
     * @param array{interview_at:string,interview_mode:string,interview_location:string,interview_note:?string} $data
     */
    public function scheduleInterview(Application $application, array $data): Application
    {
        return DB::transaction(function () use ($application, $data) {
            $a = Application::with("job.company")->whereKey($application->id)->lockForUpdate()->firstOrFail();
            $reschedule = $a->status === "interview";
            abort_unless(
                $reschedule || in_array("interview", self::nextStatuses($a->status), true),
                422,
                "Không thể mời phỏng vấn ở trạng thái này.",
            );
            $a->update($data + [
                "status" => "interview",
                "interview_response" => "pending",
                "interview_responded_at" => null,
            ]);
            UserNotification::deliver(
                $a->user_id,
                $reschedule ? "Lịch phỏng vấn đã thay đổi" : "Lời mời phỏng vấn",
                $a->job->title . " · " . self::interviewSummary($a),
                "application",
                $a->id,
            );
            return $a;
        });
    }
    /** The candidate accepts or declines; the employer is notified (RS-06, RB-12). */
    public function respondInterview(Application $application, string $response): Application
    {
        return DB::transaction(function () use ($application, $response) {
            $a = Application::with("job.company", "user")->whereKey($application->id)->lockForUpdate()->firstOrFail();
            abort_unless($a->status === "interview", 422, "Đơn này không có lời mời phỏng vấn.");
            abort_unless($a->interview_at && $a->interview_at->isFuture(), 422, "Đã qua giờ phỏng vấn.");
            $a->update(["interview_response" => $response, "interview_responded_at" => now()]);
            UserNotification::deliver(
                $a->job->company->user_id,
                $response === "accepted" ? "Ứng viên xác nhận phỏng vấn" : "Ứng viên không tham gia phỏng vấn",
                $a->user->name . " · " . $a->job->title . " · " . self::interviewSummary($a),
                "application",
                $a->id,
            );
            return $a;
        });
    }
    public static function interviewSummary(Application $a): string
    {
        return $a->interview_at?->vn()->format("H:i d/m/Y") . " · "
            . (self::INTERVIEW_MODES[$a->interview_mode] ?? $a->interview_mode) . ": " . $a->interview_location;
    }
}
