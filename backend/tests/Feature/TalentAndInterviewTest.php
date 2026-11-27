<?php
namespace Tests\Feature;
use Tests\TestCase;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Illuminate\Http\Client\Request as HttpRequest;
use Illuminate\Support\Facades\Http;
use App\Models\{Application, Company, JobInvitation, JobPost, Resume, User, UserNotification};
/** docs/ba/08-recruitment.md: talent search (RS-13, RB-09..11) and interview scheduling (RS-14, RS-06, RB-12). */
class TalentAndInterviewTest extends TestCase
{
    use RefreshDatabase;
    private User $employer;
    private JobPost $job;
    protected function setUp(): void
    {
        parent::setUp();
        $this->employer = $this->user("employer", "NTD");
        $company = Company::create(["user_id" => $this->employer->id, "name" => "Kiaisoft"]);
        $this->job = JobPost::create([
            "company_id" => $company->id,
            "title" => "Kỹ sư DevOps",
            "description" => "Vận hành hạ tầng",
            "skills" => ["Docker", "Kubernetes"],
            "location" => "Đà Nẵng",
            "employment_type" => "full_time",
            "experience_years" => 2,
        ]);
        // The fake AI scores by how many of the job's skills a candidate has.
        Http::fake(fn(HttpRequest $req) => Http::response(
            str_ends_with($req->url(), "/v1/match-candidates")
                ? collect($req["candidates"])->map(fn($c) => $this->score($c["skills"], $req["job"]["skills"]))->all()
                : $this->score($req["candidate"]["skills"] ?? [], $req["job"]["skills"] ?? []),
        ));
    }
    private function score(array $have, array $need): array
    {
        $matched = array_values(array_intersect($need, $have));
        return [
            "score" => $need ? round(100 * count($matched) / count($need), 1) : null,
            "matched_skills" => $matched,
            "missing_skills" => array_values(array_diff($need, $have)),
        ];
    }
    private function user(string $role, string $name = "Tester", array $over = []): User
    {
        return User::create($over + [
            "name" => $name,
            "email" => uniqid() . "@example.com",
            "password" => "password123",
            "role" => $role,
        ]);
    }
    private function candidate(string $name, array $skills, bool $discoverable = true, array $over = []): User
    {
        $u = $this->user("candidate", $name, $over + ["discoverable" => $discoverable, "location" => "Đà Nẵng"]);
        $cv = Resume::create([
            "user_id" => $u->id, "filename" => "cv.txt", "path" => "cv.txt", "status" => "ready",
            "analysis" => ["skills" => $skills, "experience_years" => 3],
        ]);
        $u->update(["selected_resume_id" => $cv->id]);
        return $u;
    }
    private function web(User $u): self
    {
        $this->app["auth"]->forgetGuards();
        return $this->actingAs($u);
    }
    private function api(User $u): self
    {
        $this->app["auth"]->forgetGuards();
        return $this->withToken($u->createToken("t")->plainTextToken);
    }
    private function apply(User $u, string $status = "reviewing"): Application
    {
        return Application::create([
            "user_id" => $u->id, "job_post_id" => $this->job->id,
            "resume_id" => $u->selected_resume_id, "status" => $status,
            "analysis_snapshot" => ["score" => 50],
        ]);
    }

    public function test_talent_search_ranks_only_discoverable_active_candidates(): void
    {
        $this->candidate("Giỏi", ["Docker", "Kubernetes"]);
        $this->candidate("Vừa", ["Docker"]);
        $this->candidate("Ẩn", ["Docker", "Kubernetes"], false);
        $this->candidate("Bị khoá", ["Docker", "Kubernetes"], true, ["is_active" => false]);
        $this->user("candidate", "Chưa có CV", ["discoverable" => true]);
        $page = $this->web($this->employer)->get(route("employer.jobs.candidates", $this->job))->assertOk();
        $page->assertSeeInOrder(["Giỏi", "Vừa"]);
        $page->assertDontSee("Ẩn")->assertDontSee("Bị khoá")->assertDontSee("Chưa có CV");
        $this->web($this->employer)->get(route("employer.jobs.candidates", [$this->job, "min_score" => 80]))
            ->assertSee("Giỏi")->assertDontSee("Vừa");
        // SQLite does not fold accents like MySQL does, so only case and "đ" are exercised here.
        $this->web($this->employer)->get(route("employer.jobs.candidates", [$this->job, "location" => "đà nẵng"]))
            ->assertSee("Giỏi");
        $this->web($this->employer)->get(route("employer.jobs.candidates", [$this->job, "location" => "Huế"]))
            ->assertDontSee("Giỏi");
    }
    public function test_talent_profile_hides_contact_details(): void
    {
        $c = $this->candidate("Giỏi", ["Docker"], true, ["phone" => "0905123456"]);
        $this->web($this->employer)->get(route("employer.jobs.candidates.show", [$this->job, $c]))
            ->assertOk()->assertSee("Giỏi")->assertDontSee($c->email)->assertDontSee("0905123456");
        $hidden = $this->candidate("Ẩn", ["Docker"], false);
        $this->web($this->employer)->get(route("employer.jobs.candidates.show", [$this->job, $hidden]))->assertNotFound();
    }
    public function test_other_employers_cannot_search_for_this_job(): void
    {
        $this->web($this->user("employer"))->get(route("employer.jobs.candidates", $this->job))->assertForbidden();
    }
    public function test_invite_notifies_messages_and_is_once_per_job(): void
    {
        $c = $this->candidate("Giỏi", ["Docker", "Kubernetes"]);
        $this->web($this->employer)->post(route("employer.jobs.candidates.invite", [$this->job, $c]), ["message" => "Mời bạn!"])
            ->assertRedirect()->assertSessionHas("status");
        $inv = JobInvitation::firstOrFail();
        $this->assertSame(100.0, $inv->score);
        $this->assertDatabaseHas("user_notifications", ["user_id" => $c->id, "type" => "invitation", "target_id" => $this->job->id]);
        $this->assertDatabaseHas("messages", ["user_id" => $this->employer->id]);
        // The candidate can now open the chat with the employer.
        $this->api($c)->postJson("/api/conversations", ["user_id" => $this->employer->id])->assertSuccessful();
        // RB-11: no second invitation, none for applicants or closed jobs.
        $this->web($this->employer)->post(route("employer.jobs.candidates.invite", [$this->job, $c]))->assertStatus(422);
        $applied = $this->candidate("Đã nộp", ["Docker"]);
        $this->apply($applied);
        $this->web($this->employer)->post(route("employer.jobs.candidates.invite", [$this->job, $applied]))->assertStatus(422);
        $this->job->update(["is_active" => false]);
        $other = $this->candidate("Khác", ["Docker"]);
        $this->web($this->employer)->post(route("employer.jobs.candidates.invite", [$this->job, $other]))->assertStatus(422);
        $this->assertSame(1, JobInvitation::count());
    }
    public function test_schedule_interview_then_candidate_accepts(): void
    {
        $c = $this->candidate("Ứng viên", ["Docker"]);
        $a = $this->apply($c, "shortlisted");
        $when = now()->addDays(2)->setTime(9, 30);
        $this->web($this->employer)->post(route("employer.applications.interview", $a), [
            "interview_at" => $when->format("Y-m-d\\TH:i"),
            "interview_mode" => "online",
            "interview_location" => "https://meet.example.com/abc",
            "interview_note" => "Chuẩn bị giới thiệu dự án.",
        ])->assertSessionHasNoErrors();
        $a->refresh();
        $this->assertSame("interview", $a->status);
        $this->assertSame("pending", $a->interview_response);
        $this->assertDatabaseHas("user_notifications", ["user_id" => $c->id, "title" => "Lời mời phỏng vấn", "target_id" => $a->id]);
        $this->api($c)->getJson("/api/applications/{$a->id}")->assertOk()
            ->assertJsonPath("interview_location", "https://meet.example.com/abc");
        $this->api($c)->postJson("/api/applications/{$a->id}/interview", ["response" => "accepted"])->assertOk()
            ->assertJsonPath("interview_response", "accepted");
        $this->assertDatabaseHas("user_notifications", ["user_id" => $this->employer->id, "title" => "Ứng viên xác nhận phỏng vấn"]);
        // Rescheduling asks the candidate again.
        $this->web($this->employer)->post(route("employer.applications.interview", $a), [
            "interview_at" => $when->addDay()->format("Y-m-d\\TH:i"),
            "interview_mode" => "onsite",
            "interview_location" => "12 Lê Duẩn, Đà Nẵng",
        ])->assertSessionHasNoErrors();
        $this->assertSame("pending", $a->refresh()->interview_response);
        $this->assertDatabaseHas("user_notifications", ["user_id" => $c->id, "title" => "Lịch phỏng vấn đã thay đổi"]);
        // From interview the employer can hire.
        $this->web($this->employer)->patch(route("employer.applications.review", $a), ["status" => "hired"])->assertSessionHasNoErrors();
        $this->assertSame("hired", $a->refresh()->status);
    }
    public function test_interview_time_is_entered_in_vietnam_time_and_stored_in_utc(): void
    {
        $a = $this->apply($this->candidate("Ứng viên", ["Docker"]), "shortlisted");
        $this->web($this->employer)->post(route("employer.applications.interview", $a), [
            "interview_at" => "2030-01-01T09:30", "interview_mode" => "onsite", "interview_location" => "Văn phòng",
        ])->assertSessionHasNoErrors();
        $this->assertSame("2030-01-01 02:30:00", $a->refresh()->getRawOriginal("interview_at"));
        $this->web($this->employer)->get(route("employer.applications.show", $a))->assertSee("09:30, 01/01/2030");
        $this->assertDatabaseHas("user_notifications", ["user_id" => $a->user_id, "body" => "Kỹ sư DevOps · 09:30 01/01/2030 · Trực tiếp: Văn phòng"]);
    }
    public function test_interview_rules(): void
    {
        $c = $this->candidate("Ứng viên", ["Docker"]);
        $a = $this->apply($c, "submitted");
        $body = ["interview_at" => now()->addDay()->format("Y-m-d\\TH:i"), "interview_mode" => "online", "interview_location" => "Meet"];
        // Not from "submitted"; not in the past; not via the plain status buttons.
        $this->web($this->employer)->post(route("employer.applications.interview", $a), $body)->assertStatus(422);
        $a->update(["status" => "reviewing"]);
        $this->web($this->employer)->post(route("employer.applications.interview", $a), ["interview_at" => now()->subHour()->format("Y-m-d\\TH:i")] + $body)
            ->assertSessionHasErrors("interview_at");
        $this->web($this->employer)->patch(route("employer.applications.review", $a), ["status" => "interview"])->assertSessionHasErrors("status");
        $this->assertSame("reviewing", $a->refresh()->status);
        // Candidates answer only their own interview invitations.
        $this->api($c)->postJson("/api/applications/{$a->id}/interview", ["response" => "accepted"])->assertStatus(422);
        $this->web($this->employer)->post(route("employer.applications.interview", $a), $body)->assertSessionHasNoErrors();
        $this->api($this->candidate("Khác", []))->postJson("/api/applications/{$a->id}/interview", ["response" => "accepted"])->assertForbidden();
        $this->api($c)->postJson("/api/applications/{$a->id}/interview", ["response" => "maybe"])->assertUnprocessable();
        $a->update(["interview_at" => now()->subMinute()]);
        $this->api($c)->postJson("/api/applications/{$a->id}/interview", ["response" => "declined"])->assertStatus(422);
    }
}
