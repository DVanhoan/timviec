<?php
namespace Tests\Feature;
use Tests\TestCase;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Illuminate\Support\Facades\Http;
use App\Models\{Company, InterviewSession, JobPost, User};
class InterviewTest extends TestCase
{
    use RefreshDatabase;
    private const GOOD = "Trong dự án quản lý kho tôi dùng Kotlin, kết quả giảm 30% lỗi";
    private function user(string $role = "candidate"): User
    {
        return User::create([
            "name" => "Tester",
            "email" => uniqid() . "@example.com",
            "password" => "password123",
            "role" => $role,
            "skills" => ["Kotlin", "Git"],
        ]);
    }
    private function as(User $u): self
    {
        $this->app["auth"]->forgetGuards();
        return $this->withToken($u->createToken("test")->plainTextToken);
    }
    private function plan(int $n): array
    {
        $groups = ["culture", "technical", "behavior"];
        return [
            "questions" => collect(range(0, $n - 1))->map(fn($i) => [
                "group" => $groups[min($i, 2)],
                "text" => "Main question $i?",
                "focus" => null,
            ])->all(),
            "skills" => ["matched" => ["Kotlin"], "missing" => ["Docker"]],
            "engine" => "rules",
        ];
    }
    private function turnReply(string $action, ?string $question = null): array
    {
        return [
            "action" => $action,
            "question" => $question,
            "say" => trim("Cảm ơn bạn. " . ($question ?? "")),
            "reason" => "lý do",
            "engine" => "rules",
        ];
    }
    /** Fakes the ai/ service (plan + a queue of turn replies) and the grading LLM. */
    private function fakeAi(?array $plan = null, array $turns = [], $grade = null): void
    {
        config(["services.anthropic.key" => "test-key"]);
        Http::swap(new \Illuminate\Http\Client\Factory());
        Http::fake([
            "*/v1/interview/plan" => $plan === null ? Http::response([], 500) : Http::response($plan),
            "*/v1/interview/turn" => Http::sequence(array_map(fn($t) => is_array($t) ? Http::response($t) : $t, $turns))
                ->whenEmpty(Http::response($this->turnReply("next", "unused"))),
            "api.anthropic.com/*" => $grade ?? Http::response([], 500),
        ]);
    }
    private function grade(array $json)
    {
        return Http::response(["content" => [["type" => "text", "text" => json_encode($json)]]]);
    }
    private function evaluation(array $positions, int $score = 8): array
    {
        return [
            "overall_score" => 100,
            "summary" => "Trả lời đúng trọng tâm nhưng thiếu ví dụ.",
            "criteria" => [
                ["code" => "relevance", "score" => $score, "reason" => "Đúng trọng tâm."],
                ["code" => "expertise", "score" => 6, "reason" => "Chưa sâu."],
                ["code" => "structure", "score" => 7, "reason" => "Có thứ tự."],
                ["code" => "clarity", "score" => 7, "reason" => "Mạch lạc."],
                ["code" => "evidence", "score" => 5, "reason" => "Thiếu số liệu."],
            ],
            "strengths" => ["Mạch lạc"],
            "improvements" => ["Thêm ví dụ"],
            "questions" => collect($positions)->map(fn($p) => [
                "index" => $p, "score" => 7, "feedback" => "Ổn.", "better_answer_outline" => "Nêu ví dụ.",
            ])->all(),
        ];
    }
    private function body(array $over = []): array
    {
        return array_merge([
            "role" => "Android Developer",
            "level" => "Junior",
            "language" => "vi",
            "mode" => "practice",
            "question_count" => 3,
        ], $over);
    }
    private function create(User $u, int $n = 3, array $turns = []): array
    {
        $this->fakeAi($this->plan($n), $turns);
        return $this->as($u)->postJson("/api/interviews", $this->body(["question_count" => $n]))
            ->assertCreated()->json();
    }
    private function answer(User $u, int $id, int $pos, string $text = self::GOOD)
    {
        return $this->as($u)->postJson("/api/interviews/$id/answers", ["position" => $pos, "answer" => $text]);
    }
    private function job(bool $active = true): JobPost
    {
        $owner = $this->user("employer");
        $company = Company::create(["user_id" => $owner->id, "name" => "Kiaisoft"]);
        return JobPost::create([
            "company_id" => $company->id,
            "title" => "Kỹ sư DevOps",
            "description" => "Vận hành hạ tầng.",
            "requirements" => "Có kinh nghiệm Docker.",
            "skills" => ["Docker", "Kotlin"],
            "location" => "Đà Nẵng",
            "employment_type" => "full_time",
            "experience_years" => 1,
            "is_active" => $active,
        ]);
    }

    public function test_creates_session_with_only_the_first_question(): void
    {
        $s = $this->create($this->user(), 4);
        $this->assertSame("in_progress", $s["status"]);
        $this->assertSame(4, $s["question_count"]);
        $this->assertCount(1, $s["turns"]);
        $this->assertSame("main", $s["turns"][0]["kind"]);
        $this->assertStringStartsWith("Chào bạn", $s["turns"][0]["say"]);
        $this->assertStringEndsWith("Main question 0?", $s["turns"][0]["say"]);
        $this->assertSame(["culture", "technical", "behavior", "behavior"], $s["plan_groups"]);
        $this->assertFalse($s["done"]);
        $this->assertDatabaseCount("interview_turns", 1);
    }
    public function test_validates_role_and_counts(): void
    {
        $u = $this->user();
        $this->fakeAi($this->plan(3));
        $this->as($u)->postJson("/api/interviews", $this->body(["role" => "x"]))->assertUnprocessable();
        $this->as($u)->postJson("/api/interviews", $this->body(["role" => null]))->assertUnprocessable();
        $this->as($u)->postJson("/api/interviews", $this->body(["role" => "Dev https://spam.example"]))->assertUnprocessable();
        $this->as($u)->postJson("/api/interviews", $this->body(["question_count" => 2]))->assertUnprocessable();
        $this->as($u)->postJson("/api/interviews", $this->body(["level" => "God"]))->assertUnprocessable();
        $this->assertDatabaseCount("interview_sessions", 0);
    }
    public function test_daily_limit_is_enforced(): void
    {
        $u = $this->user();
        foreach (range(1, 5) as $_) {
            $this->create($u);
        }
        $this->as($u)->postJson("/api/interviews", $this->body())->assertStatus(429);
        $this->assertDatabaseCount("interview_sessions", 5);
    }
    public function test_ai_failure_creates_nothing(): void
    {
        $this->fakeAi(null);
        $this->as($this->user())->postJson("/api/interviews", $this->body())->assertStatus(503);
        $this->assertDatabaseCount("interview_sessions", 0);
    }
    public function test_wrong_question_count_from_ai_is_rejected(): void
    {
        $this->fakeAi($this->plan(2));
        $this->as($this->user())->postJson("/api/interviews", $this->body())->assertStatus(503);
        $this->assertDatabaseCount("interview_sessions", 0);
    }
    public function test_follow_up_stays_on_the_same_main_question(): void
    {
        $u = $this->user();
        $s = $this->create($u, 3, [$this->turnReply("follow_up", "Bạn cho ví dụ cụ thể được không?")]);
        $this->answer($u, $s["id"], 0, "ngắn quá")->assertUnprocessable();
        $r = $this->answer($u, $s["id"], 0, "Tôi thích làm Android vì nó thú vị")->assertOk()->json();
        $this->assertCount(2, $r["turns"]);
        $this->assertSame("follow_up", $r["turns"][1]["kind"]);
        $this->assertSame(0, $r["turns"][1]["main_index"]);
        $this->assertSame("Bạn cho ví dụ cụ thể được không?", $r["turns"][1]["question"]);
        $this->assertSame(1, $r["answered"]); // still on main question 1 of 3
        $this->answer($u, $s["id"], 0, "Một câu trả lời khác nhưng đã quá muộn rồi")->assertStatus(409);
        $this->answer($u, $s["id"], 9)->assertNotFound();
        // The AI only sees the thread of the current main question, with the answer as data.
        Http::assertSent(fn($req) => str_ends_with($req->url(), "/v1/interview/turn")
            && $req["main_index"] === 0 && $req["follow_ups"] === 0
            && $req["history"][0]["answer"] === "Tôi thích làm Android vì nó thú vị");
    }
    public function test_next_main_question_comes_from_the_stored_plan(): void
    {
        $u = $this->user();
        $s = $this->create($u, 3, [$this->turnReply("next", "Injected question from the model?")]);
        $r = $this->answer($u, $s["id"], 0)->assertOk()->json();
        $this->assertSame("main", $r["turns"][1]["kind"]);
        $this->assertSame(1, $r["turns"][1]["main_index"]);
        $this->assertSame("Main question 1?", $r["turns"][1]["question"]);
        $this->assertSame("Main question 1?", $r["turns"][1]["say"]);
    }
    public function test_end_action_marks_the_interview_done(): void
    {
        $u = $this->user();
        $s = $this->create($u, 3, [
            $this->turnReply("next", "Main question 1?"),
            $this->turnReply("next", "Main question 2?"),
            $this->turnReply("end"),
        ]);
        $this->answer($u, $s["id"], 0)->assertOk();
        $this->answer($u, $s["id"], 1)->assertOk();
        $r = $this->answer($u, $s["id"], 2)->assertOk()->json();
        $this->assertTrue($r["done"]);
        $this->assertCount(3, $r["turns"]);
        $this->assertSame(3, $r["answered"]);
    }
    public function test_interview_continues_when_the_turn_service_fails(): void
    {
        $u = $this->user();
        $s = $this->create($u, 3, [Http::response([], 500)]);
        $r = $this->answer($u, $s["id"], 0)->assertOk()->json();
        $this->assertCount(2, $r["turns"]);
        $this->assertSame("Main question 1?", $r["turns"][1]["question"]);
    }
    public function test_session_for_a_job_post_sends_job_and_cv_context(): void
    {
        $u = $this->user();
        $job = $this->job();
        $this->fakeAi($this->plan(3));
        $s = $this->as($u)->postJson("/api/interviews", $this->body(["role" => null, "job_post_id" => $job->id]))
            ->assertCreated()->json();
        $this->assertSame("Kỹ sư DevOps", $s["role"]);
        $this->assertSame(["id" => $job->id, "title" => "Kỹ sư DevOps", "company" => "Kiaisoft"], $s["job"]);
        $this->assertSame(["Docker"], $s["skills"]["missing"]);
        Http::assertSent(fn($req) => str_ends_with($req->url(), "/v1/interview/plan")
            && $req["job"]["skills"] === ["Docker", "Kotlin"]
            && $req["candidate"]["skills"] === ["Kotlin", "Git"]);
    }
    public function test_closed_job_post_cannot_be_practised(): void
    {
        $this->fakeAi($this->plan(3));
        $this->as($this->user())->postJson("/api/interviews", $this->body(["job_post_id" => $this->job(false)->id]))
            ->assertNotFound();
        $this->assertDatabaseCount("interview_sessions", 0);
    }
    public function test_fewer_than_two_answers_is_insufficient_data(): void
    {
        $u = $this->user();
        $s = $this->create($u);
        $this->answer($u, $s["id"], 0)->assertOk();
        $r = $this->as($u)->postJson("/api/interviews/{$s["id"]}/finish")->assertOk()->json();
        $this->assertSame("insufficient_data", $r["status"]);
        $this->assertNull($r["overall_score"]);
        Http::assertNotSent(fn($req) => str_contains($req->url(), "anthropic"));
    }
    public function test_grading_computes_score_on_server_and_is_immutable(): void
    {
        $u = $this->user();
        $s = $this->create($u);
        $this->answer($u, $s["id"], 0)->assertOk();
        $this->answer($u, $s["id"], 1, "Tôi dùng Kotlin và Jetpack Compose cho dự án cá nhân")->assertOk();
        $this->fakeAi($this->plan(3), [], $this->grade($this->evaluation([0, 1])));
        $r = $this->as($u)->postJson("/api/interviews/{$s["id"]}/finish")->assertOk()->json();
        $this->assertSame("evaluated", $r["status"]);
        $this->assertSame(67, $r["overall_score"]); // not the 100 the model claimed
        $this->assertSame("Khá tốt", $r["label"]);
        $this->assertCount(2, $r["evaluation"]["questions"]);
        Http::assertSent(fn($req) => str_contains($req->url(), "anthropic")
            && str_contains($req["messages"][0]["content"], "<answer>")
            && str_contains($req["system"], "DATA"));
        $this->as($u)->postJson("/api/interviews/{$s["id"]}/finish")->assertStatus(409);
        $this->answer($u, $s["id"], 2)->assertStatus(409);
    }
    public function test_invalid_ai_output_fails_then_retry_succeeds(): void
    {
        $u = $this->user();
        $s = $this->create($u);
        $this->answer($u, $s["id"], 0)->assertOk();
        $this->answer($u, $s["id"], 1, "Tôi dùng Kotlin và Jetpack Compose cho dự án cá nhân")->assertOk();
        $this->fakeAi($this->plan(3), [], $this->grade($this->evaluation([0, 1], 11)));
        $this->as($u)->postJson("/api/interviews/{$s["id"]}/finish")->assertStatus(503);
        $this->assertSame("evaluation_failed", InterviewSession::find($s["id"])->status);
        $this->assertNull(InterviewSession::find($s["id"])->overall_score);
        $this->fakeAi($this->plan(3), [], $this->grade($this->evaluation([0, 1])));
        $this->as($u)->postJson("/api/interviews/{$s["id"]}/finish")->assertOk()
            ->assertJsonPath("status", "evaluated");
    }
    public function test_evaluation_must_cover_exactly_the_answered_questions(): void
    {
        $u = $this->user();
        $s = $this->create($u);
        $this->answer($u, $s["id"], 0)->assertOk();
        $this->answer($u, $s["id"], 1, "Tôi dùng Kotlin và Jetpack Compose cho dự án cá nhân")->assertOk();
        $this->fakeAi($this->plan(3), [], $this->grade($this->evaluation([0, 2])));
        $this->as($u)->postJson("/api/interviews/{$s["id"]}/finish")->assertStatus(503);
    }
    public function test_sessions_are_private_and_candidate_only(): void
    {
        $a = $this->user();
        $b = $this->user();
        $s = $this->create($a);
        $this->as($b)->getJson("/api/interviews/{$s["id"]}")->assertNotFound();
        $this->as($b)->deleteJson("/api/interviews/{$s["id"]}")->assertNotFound();
        $this->as($b)->getJson("/api/interviews")->assertOk()->assertJsonCount(0);
        $this->as($this->user("employer"))->getJson("/api/interviews")->assertForbidden();
    }
    public function test_list_and_delete(): void
    {
        $u = $this->user();
        $s = $this->create($u);
        $this->as($u)->getJson("/api/interviews")->assertOk()->assertJsonCount(1)
            ->assertJsonPath("0.id", $s["id"]);
        $this->as($u)->deleteJson("/api/interviews/{$s["id"]}")->assertNoContent();
        $this->assertDatabaseCount("interview_turns", 0);
    }
}
