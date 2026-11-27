<?php
namespace App\Http\Controllers\Api;
use App\Models\{InterviewSession, InterviewTurn, JobPost, Resume};
use App\Services\{InterviewAi, InterviewScoring};
use Illuminate\Http\Request;
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Str;
use Symfony\Component\HttpKernel\Exception\HttpException;
class InterviewController
{
    private const DAILY_LIMIT = 5;
    private const MIN_WORDS = 5;
    private const GREETING = [
        "vi" => "Chào bạn, mình là người phỏng vấn AI cho vị trí %s. Chúng ta bắt đầu nhé.",
        "en" => "Hi, I am your AI interviewer for the %s position. Let's begin.",
    ];
    private function words(string $s): int
    {
        return count(preg_split("/\s+/u", trim($s), -1, PREG_SPLIT_NO_EMPTY));
    }
    private function owned(Request $r, InterviewSession $s): InterviewSession
    {
        abort_unless($s->user_id === $r->user()->id, 404);
        return $s;
    }
    private function summary(InterviewSession $s): array
    {
        $answered = $s->turns->whereNotNull("answer");
        return [
            "id" => $s->id,
            "role" => $s->role,
            "level" => $s->level,
            "language" => $s->language,
            "mode" => $s->mode,
            "status" => $s->status,
            "question_count" => $s->question_count,
            // Main questions answered; follow-ups belong to their main question.
            "answered" => $answered->pluck("main_index")->unique()->count(),
            "overall_score" => $s->overall_score,
            "label" => InterviewSession::label($s->overall_score),
            "job" => $s->context["job"] ?? null,
            "created_at" => $s->created_at,
            "finished_at" => $s->finished_at,
        ];
    }
    private function detail(InterviewSession $s): array
    {
        $s->load("turns");
        return $this->summary($s) + [
            "turns" => $s->turns->map(fn($t) => [
                "position" => $t->position,
                "kind" => $t->kind,
                "main_index" => $t->main_index,
                "group" => $t->group,
                "question" => $t->question,
                "say" => $t->say ?? $t->question,
                "answer" => $t->answer,
            ])->values(),
            // Groups only, so the roadmap can show progress without revealing later questions.
            "plan_groups" => collect($s->plan ?? [])->pluck("group")->values(),
            "skills" => $s->context["skills"] ?? ["matched" => [], "missing" => []],
            "engine" => $s->engine,
            // The interviewer has nothing more to ask: every turn is answered.
            "done" => $s->status === "in_progress" && $s->turns->isNotEmpty() && $s->turns->every(fn($t) => $t->answer !== null),
            "evaluation" => $s->evaluation,
            "error" => $s->status === "evaluation_failed" ? $s->error : null,
        ];
    }
    /** Skills and experience from the CV the candidate selected, else their latest analysed CV. */
    private function candidate(Request $r): ?array
    {
        $user = $r->user();
        $cv = Resume::where("user_id", $user->id)->where("status", "ready")
            ->orderByRaw("id = ? desc", [(int) $user->selected_resume_id])
            ->latest("id")
            ->first();
        $skills = array_values(array_unique(array_merge($cv?->analysis["skills"] ?? [], $user->skills ?? [])));
        if (!$cv && !$skills) {
            return null;
        }
        return [
            "skills" => array_slice($skills, 0, 150),
            "experience_years" => $cv?->analysis["experience_years"] ?? null,
        ];
    }
    private function jobContext(JobPost $job): array
    {
        return [
            "title" => $job->title,
            "description" => Str::limit((string) $job->description, 9000, ""),
            "requirements" => Str::limit((string) $job->requirements, 9000, ""),
            "skills" => array_slice($job->skills ?? [], 0, 150),
            "experience_years" => $job->experience_years,
        ];
    }
    public function index(Request $r)
    {
        $items = InterviewSession::with("turns")
            ->where("user_id", $r->user()->id)
            ->latest("id")
            ->limit(100)
            ->get();
        return $items->map(fn($s) => $this->summary($s))->values();
    }
    public function show(Request $r, InterviewSession $interview)
    {
        return $this->detail($this->owned($r, $interview));
    }
    public function store(Request $r, InterviewAi $ai)
    {
        $v = $r->validate([
            "job_post_id" => "nullable|integer",
            "role" => ["required_without:job_post_id", "nullable", "string", "min:2", "max:80", "not_regex:/https?:|www\./i"],
            "level" => "required|in:Intern,Fresher,Junior,Middle,Senior",
            "language" => "required|in:vi,en",
            "mode" => "required|in:practice,real",
            "question_count" => "required|integer|between:3,8",
        ]);
        $job = null;
        if (!empty($v["job_post_id"])) {
            $job = JobPost::with("company:id,name")->open()->find($v["job_post_id"]);
            abort_unless($job, 404, "Tin tuyển dụng không còn mở.");
        }
        $role = $job ? Str::limit($job->title, 80, "") : $v["role"];
        $today = InterviewSession::where("user_id", $r->user()->id)
            ->where("created_at", ">=", now()->startOfDay())
            ->count();
        if ($today >= self::DAILY_LIMIT) {
            throw new HttpException(
                429,
                "Bạn đã dùng hết " . self::DAILY_LIMIT . " buổi hôm nay. Thử lại sau 00:00 ngày mai.",
            );
        }
        $candidate = $this->candidate($r);
        try {
            $plan = $ai->plan($role, $v["level"], $v["language"], $v["question_count"], $job ? $this->jobContext($job) : null, $candidate);
        } catch (\UnexpectedValueException $e) {
            throw new HttpException(503, "AI chưa tạo được câu hỏi, vui lòng thử lại.", $e);
        }
        $questions = collect($plan["questions"])->map(fn($q) => [
            "group" => $q["group"],
            "text" => trim($q["text"]),
            "focus" => $q["focus"] ?? null,
        ])->all();
        $session = DB::transaction(function () use ($r, $v, $role, $job, $plan, $questions, $candidate) {
            $s = InterviewSession::create([
                "user_id" => $r->user()->id,
                "job_post_id" => $job?->id,
                "role" => $role,
                "level" => $v["level"],
                "language" => $v["language"],
                "mode" => $v["mode"],
                "question_count" => $v["question_count"],
                "status" => "in_progress",
                "plan" => $questions,
                "context" => [
                    "job" => $job ? ["id" => $job->id, "title" => $job->title, "company" => $job->company?->name] : null,
                    "skills" => $plan["skills"] ?? ["matched" => [], "missing" => []],
                    "candidate" => $candidate,
                ],
                "engine" => $plan["engine"] ?? null,
            ]);
            InterviewTurn::create([
                "interview_session_id" => $s->id,
                "position" => 0,
                "kind" => "main",
                "main_index" => 0,
                "group" => $questions[0]["group"],
                "question" => $questions[0]["text"],
                "say" => sprintf(self::GREETING[$v["language"]], $role) . " " . $questions[0]["text"],
            ]);
            return $s;
        });
        return response()->json($this->detail($session), 201);
    }
    public function answer(Request $r, InterviewSession $interview, InterviewAi $ai)
    {
        $this->owned($r, $interview);
        $v = $r->validate([
            "position" => "required|integer|min:0",
            "answer" => "required|string|max:4000",
        ]);
        abort_unless($interview->status === "in_progress", 409, "Buổi này đã kết thúc.");
        $turn = $interview->turns()->where("position", $v["position"])->first();
        abort_unless($turn, 404, "Không có câu hỏi này.");
        abort_if($turn->answer !== null, 409, "Câu này đã được trả lời, không thể trả lời lại.");
        if ($this->words($v["answer"]) < self::MIN_WORDS) {
            return response()->json(
                ["message" => "Câu trả lời cần ít nhất " . self::MIN_WORDS . " từ."],
                422,
            );
        }
        $turn->update(["answer" => trim($v["answer"]), "answered_at" => now()]);
        $this->advance($interview, $turn, $ai);
        return $this->detail($interview->refresh());
    }
    /** Asks the interviewer for its next move and stores the next turn, if any. */
    private function advance(InterviewSession $s, InterviewTurn $turn, InterviewAi $ai): void
    {
        $plan = $s->plan ?? [];
        $thread = $s->turns()->where("main_index", $turn->main_index)->whereNotNull("answer")->get();
        try {
            $next = $ai->turn([
                "role" => $s->role,
                "level" => $s->level,
                "language" => $s->language,
                "questions" => collect($plan)->map(fn($q) => ["group" => $q["group"], "text" => $q["text"]])->all(),
                "history" => $thread->map(fn($t) => [
                    "kind" => $t->kind,
                    "group" => $t->group,
                    "question" => $t->question,
                    "answer" => $t->answer,
                ])->values()->all(),
                "main_index" => $turn->main_index,
                "follow_ups" => $thread->where("kind", "follow_up")->count(),
            ]);
        } catch (\Throwable $e) {
            // The interview must not stall when the AI service is down: move on without a follow-up.
            report($e);
            $next = ["action" => $turn->main_index + 1 < count($plan) ? "next" : "end", "reason" => "", "say" => null];
        }
        $turn->update(["ai_reason" => Str::limit((string) ($next["reason"] ?? ""), 290)]);
        $base = ["interview_session_id" => $s->id, "position" => $turn->position + 1];
        if ($next["action"] === "follow_up") {
            InterviewTurn::create($base + [
                "kind" => "follow_up",
                "main_index" => $turn->main_index,
                "group" => $turn->group,
                "question" => trim($next["question"]),
                "say" => $next["say"] ?? $next["question"],
            ]);
        } elseif ($next["action"] === "next" && isset($plan[$turn->main_index + 1])) {
            // Main questions always come from the stored plan, never from the turn reply.
            $q = $plan[$turn->main_index + 1];
            $say = (string) ($next["say"] ?? "");
            InterviewTurn::create($base + [
                "kind" => "main",
                "main_index" => $turn->main_index + 1,
                "group" => $q["group"],
                "question" => $q["text"],
                "say" => str_contains($say, $q["text"]) ? $say : $q["text"],
            ]);
        }
    }
    public function finish(Request $r, InterviewSession $interview, InterviewAi $ai)
    {
        $this->owned($r, $interview);
        abort_if(
            in_array($interview->status, ["evaluated", "insufficient_data"], true),
            409,
            "Kết quả buổi này đã có và không thể chấm lại.",
        );
        $answered = $interview->turns()->whereNotNull("answer")->get();
        if ($answered->count() < 2) {
            $interview->update(["status" => "insufficient_data", "finished_at" => now()]);
            return $this->detail($interview->refresh());
        }
        $positions = $answered->pluck("position")->map(fn($p) => (int) $p)->all();
        try {
            $raw = $ai->grade(
                $interview->role,
                $interview->level,
                $interview->language,
                $answered->map(fn($t) => [
                    "position" => (int) $t->position,
                    "question" => $t->question,
                    "answer" => $t->answer,
                ])->all(),
            );
            $eval = InterviewScoring::validate($raw, $positions);
        } catch (\Throwable $e) {
            $interview->update([
                "status" => "evaluation_failed",
                "error" => $e instanceof HttpException ? $e->getMessage() : "Chấm điểm lỗi, vui lòng thử lại.",
            ]);
            throw new HttpException(503, "Chấm điểm chưa thành công, bạn có thể thử lại.", $e);
        }
        $interview->update([
            "status" => "evaluated",
            "evaluation" => $eval,
            "overall_score" => $eval["overall_score"],
            "error" => null,
            "finished_at" => now(),
        ]);
        return $this->detail($interview->refresh());
    }
    public function destroy(Request $r, InterviewSession $interview)
    {
        $this->owned($r, $interview)->delete();
        return response()->noContent();
    }
}
