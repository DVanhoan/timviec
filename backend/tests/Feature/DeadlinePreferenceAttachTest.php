<?php
namespace Tests\Feature;
use Tests\TestCase;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Illuminate\Http\Client\Request as HttpRequest;
use Illuminate\Support\Facades\Http;
use App\Models\{Application, Company, InterviewSession, JobPost, Resume, User, UserNotification};
/** docs/ba/08-recruitment.md: deadlines (RS-10b, RB-13), preferences and alerts (RS-07, RB-14/15), attached practice interviews (RS-08, RB-16). */
class DeadlinePreferenceAttachTest extends TestCase
{
    use RefreshDatabase;
    private User $employer;
    private Company $company;
    protected function setUp(): void
    {
        parent::setUp();
        $this->employer = $this->user("employer");
        $this->company = Company::create(["user_id" => $this->employer->id, "name" => "Kiaisoft"]);
        // Fake AI: score = share of the job's skills the candidate has.
        Http::fake(function (HttpRequest $req) {
            $score = fn($have, $need) => [
                "score" => $need ? round(100 * count(array_intersect($need, $have)) / count($need), 1) : null,
                "matched_skills" => array_values(array_intersect($need, $have)),
                "missing_skills" => array_values(array_diff($need, $have)),
            ];
            return Http::response(match (true) {
                str_ends_with($req->url(), "/v1/match-candidates") => collect($req["candidates"])->map(fn($c) => $score($c["skills"], $req["job"]["skills"]))->all(),
                str_ends_with($req->url(), "/v1/match-batch") => collect($req["jobs"])->map(fn($j) => $score($req["candidate"]["skills"], $j["skills"]))->all(),
                default => $score($req["candidate"]["skills"] ?? [], $req["job"]["skills"] ?? []),
            });
        });
    }
    private function user(string $role, array $over = []): User
    {
        return User::create($over + ["name" => "Tester", "email" => uniqid() . "@example.com", "password" => "password123", "role" => $role]);
    }
    private function candidate(array $skills, array $prefs = null): User
    {
        $u = $this->user("candidate", ["job_preferences" => $prefs]);
        $cv = Resume::create([
            "user_id" => $u->id, "filename" => "cv.txt", "path" => "cv.txt", "status" => "ready",
            "analysis" => ["skills" => $skills, "experience_years" => 2],
        ]);
        $u->update(["selected_resume_id" => $cv->id]);
        return $u;
    }
    private function job(array $over = []): JobPost
    {
        return JobPost::create($over + [
            "company_id" => $this->company->id, "title" => "Lập trình viên Android", "description" => "Android",
            "skills" => ["Kotlin", "Android"], "location" => "Đà Nẵng", "employment_type" => "full_time",
            "experience_years" => 1, "salary_min" => 15_000_000, "salary_max" => 25_000_000, "currency" => "VND",
        ]);
    }
    private function api(User $u): self
    {
        $this->app["auth"]->forgetGuards();
        return $this->withToken($u->createToken("t")->plainTextToken);
    }
    private function web(User $u): self
    {
        $this->app["auth"]->forgetGuards();
        return $this->actingAs($u);
    }
    private function jobForm(array $over = []): array
    {
        return $over + [
            "title" => "Lập trình viên Android", "description" => "Phát triển ứng dụng", "skills" => "Kotlin, Android",
            "location" => "Đà Nẵng", "employment_type" => "full_time", "workplace" => "on_site", "category" => "Technology",
            "level" => "Junior", "experience_years" => 1, "currency" => "VND", "is_active" => 1,
        ];
    }

    public function test_expired_jobs_are_closed_everywhere_and_then_switched_off(): void
    {
        $open = $this->job(["deadline" => JobPost::today()]); // last day still open
        $expired = $this->job(["title" => "Hết hạn", "deadline" => now("Asia/Ho_Chi_Minh")->subDay()->toDateString()]);
        $c = $this->candidate(["Kotlin", "Android"]);
        $this->api($c)->getJson("/api/jobs")->assertOk()->assertJsonCount(1, "data")->assertJsonPath("data.0.id", $open->id);
        $this->api($c)->getJson("/api/jobs/{$expired->id}")->assertNotFound();
        $this->api($c)->postJson("/api/jobs/{$expired->id}/apply")->assertNotFound();
        $this->assertNotContains($expired->id, array_column(array_column($this->api($c)->getJson("/api/recommendations")->json(), "job"), "id"));
        // The daily task switches it off and tells the employer.
        $this->artisan("app:close-expired-jobs")->assertSuccessful();
        $this->assertFalse($expired->refresh()->is_active);
        $this->assertTrue($open->refresh()->is_active);
        $this->assertDatabaseHas("user_notifications", ["user_id" => $this->employer->id, "title" => "Tin đã hết hạn", "target_id" => $expired->id]);
        $this->web($this->employer)->get(route("employer.jobs.index"))->assertSee("Hết hạn");
    }
    public function test_deadline_cannot_be_in_the_past(): void
    {
        $this->web($this->employer)->post(route("employer.jobs.store"), $this->jobForm(["deadline" => now()->subDays(2)->toDateString()]))
            ->assertSessionHasErrors("deadline");
        $this->web($this->employer)->post(route("employer.jobs.store"), $this->jobForm(["deadline" => ""]))->assertSessionHasNoErrors();
        $this->assertNull(JobPost::firstOrFail()->deadline);
    }
    public function test_preferences_are_validated_and_saved(): void
    {
        $c = $this->candidate([]);
        $this->api($c)->getJson("/api/job-preferences")->assertOk()->assertJsonPath("alert", false);
        $body = ["roles" => ["Android"], "locations" => ["da nang"], "employment_types" => ["full_time"], "workplaces" => ["remote"], "salary_min" => 20, "alert" => true];
        $this->api($c)->putJson("/api/job-preferences", $body)->assertOk()->assertJsonPath("salary_min", 20);
        $this->api($c)->putJson("/api/job-preferences", ["employment_types" => ["forever"]] + $body)->assertUnprocessable();
        $this->api($c)->putJson("/api/job-preferences", ["roles" => array_fill(0, 6, "Dev")] + $body)->assertUnprocessable();
    }
    public function test_preferences_raise_matching_jobs_in_recommendations(): void
    {
        // Same skills, so the same match score: preferences decide the order (RB-14).
        $hanoi = $this->job(["title" => "Kỹ sư Kotlin", "location" => "Hà Nội"]);
        $danang = $this->job(["title" => "Lập trình viên Android", "location" => "Đà Nẵng"]);
        $c = $this->candidate(["Kotlin", "Android"], [
            "roles" => ["lap trinh vien android"], "locations" => ["da nang"], "employment_types" => [], "workplaces" => [],
            "salary_min" => 20, "alert" => false,
        ]);
        $r = $this->api($c)->getJson("/api/recommendations")->assertOk()->json();
        $this->assertSame($danang->id, $r[0]["job"]["id"]);
        $this->assertSame(8, $r[0]["preference"]["bonus"]);
        $this->assertSame(["đúng vị trí mong muốn", "đúng nơi làm", "lương đạt mong muốn"], $r[0]["preference"]["reasons"]);
        $this->assertSame($r[0]["match"]["score"], $r[1]["match"]["score"]); // the displayed score is unchanged
    }
    public function test_new_job_alerts_only_candidates_who_want_and_fit_it_once(): void
    {
        $prefs = ["roles" => ["Android"], "locations" => ["Đà Nẵng"], "employment_types" => [], "workplaces" => [], "salary_min" => null, "alert" => true];
        $fit = $this->candidate(["Kotlin", "Android"], $prefs);
        $lowScore = $this->candidate(["PHP"], $prefs);
        $otherCity = $this->candidate(["Kotlin", "Android"], ["locations" => ["Hà Nội"]] + $prefs);
        $noAlert = $this->candidate(["Kotlin", "Android"], ["alert" => false] + $prefs);
        $this->web($this->employer)->post(route("employer.jobs.store"), $this->jobForm())->assertSessionHasNoErrors();
        $job = JobPost::firstOrFail();
        $this->assertSame([$fit->id], UserNotification::where("type", "job")->pluck("user_id")->all());
        $this->assertDatabaseHas("user_notifications", ["user_id" => $fit->id, "title" => "Việc mới phù hợp", "target_id" => $job->id]);
        // Reopening the same job does not alert twice (RB-15).
        $this->web($this->employer)->post(route("employer.jobs.toggle", $job));
        $this->web($this->employer)->post(route("employer.jobs.toggle", $job));
        $this->assertSame(1, UserNotification::where("type", "job")->count());
    }
    public function test_candidate_can_attach_only_own_graded_practice_interview(): void
    {
        $job = $this->job();
        $c = $this->candidate(["Kotlin", "Android"]);
        $session = fn(User $u, string $status) => InterviewSession::create([
            "user_id" => $u->id, "role" => "Android Developer", "level" => "Junior", "language" => "vi", "mode" => "practice",
            "status" => $status, "question_count" => 3, "overall_score" => $status === "evaluated" ? 78 : null,
            "evaluation" => $status === "evaluated" ? [
                "summary" => "Trả lời rõ ràng, cần thêm số liệu.",
                "criteria" => [["code" => "relevance", "score" => 8, "reason" => "Đúng trọng tâm."]],
            ] : null,
            "finished_at" => now(),
        ]);
        $mine = $session($c, "evaluated");
        $this->api($c)->postJson("/api/jobs/{$job->id}/apply", ["interview_session_id" => $session($c, "in_progress")->id])->assertStatus(422);
        $this->api($c)->postJson("/api/jobs/{$job->id}/apply", ["interview_session_id" => $session($this->candidate([]), "evaluated")->id])->assertStatus(422);
        $id = $this->api($c)->postJson("/api/jobs/{$job->id}/apply", ["interview_session_id" => $mine->id])->assertCreated()->json("id");
        $this->assertSame($mine->id, Application::find($id)->interview_session_id);
        $this->web($this->employer)->get(route("employer.applications.show", $id))->assertOk()
            ->assertSee("Kết quả luyện phỏng vấn với AI")->assertSee("Trả lời rõ ràng, cần thêm số liệu.")->assertSee("8/10");
    }
}
