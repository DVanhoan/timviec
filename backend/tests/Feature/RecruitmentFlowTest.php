<?php
namespace Tests\Feature;
use Tests\TestCase;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Illuminate\Support\Facades\{DB, Http, Mail};
use App\Models\{User, Company, JobPost, Resume, Application};
class RecruitmentFlowTest extends TestCase
{
    use RefreshDatabase;
    private function user(string $role = "candidate"): User
    {
        return User::create([
            "name" => "Tester",
            "email" => uniqid() . "@example.com",
            "password" => "password123",
            "role" => $role,
        ]);
    }
    private function as(User $u): self
    {
        $this->app["auth"]->forgetGuards();
        return $this->withToken($u->createToken("test")->plainTextToken);
    }
    private function job(User $employer): JobPost
    {
        $c = Company::create([
            "user_id" => $employer->id,
            "name" => "Test company",
        ]);
        return JobPost::create([
            "company_id" => $c->id,
            "title" => "Kotlin Engineer",
            "description" => "Android Kotlin work",
            "skills" => ["Kotlin"],
            "location" => "Da Nang",
            "employment_type" => "full_time",
            "experience_years" => 1,
            "workplace" => "remote",
            "category" => "Technology",
            "salary_min" => 100,
            "salary_max" => 200,
        ]);
    }
    public function test_registration_cannot_escalate_to_admin(): void
    {
        $this->postJson("/api/register", [
            "name" => "Bad",
            "email" => "bad@example.com",
            "password" => "password123",
            "role" => "admin",
        ])->assertUnprocessable();
        $this->postJson("/api/register", [
            "name" => "Employer",
            "email" => "boss@example.com",
            "password" => "password123",
            "role" => "employer",
        ])->assertUnprocessable();
        $this->assertDatabaseCount("users", 0);
        $this->postJson("/api/register", [
            "name" => "Candidate",
            "email" => "Mixed@Example.com",
            "password" => "password123",
        ])
            ->assertCreated()
            ->assertJsonPath("user.role", "candidate")
            ->assertJsonPath("user.email", "mixed@example.com");
    }
    public function test_mobile_api_rejects_employer_and_admin_accounts(): void
    {
        foreach (["employer", "admin"] as $role) {
            $u = $this->user($role);
            $this->postJson("/api/login", [
                "email" => $u->email,
                "password" => "password123",
            ])->assertForbidden();
            $this->as($u)->getJson("/api/jobs")->assertForbidden();
        }
    }
    public function test_profile_entries_are_private_and_validate_dates(): void
    {
        $one = $this->user();
        $two = $this->user();
        $body = [
            "kind" => "experience",
            "data" => [
                "title" => "Dev",
                "company" => "A",
                "start_date" => "2024-01-01",
                "end_date" => "2023-01-01",
            ],
        ];
        $this->as($one)
            ->postJson("/api/profile/entries", $body)
            ->assertUnprocessable();
        $body["data"]["end_date"] = "2025-01-01";
        $id = $this->as($one)
            ->postJson("/api/profile/entries", $body)
            ->assertCreated()
            ->json("id");
        $this->as($two)
            ->deleteJson("/api/profile/entries/" . $id)
            ->assertForbidden();
        $this->as($one)->getJson("/api/profile")->assertJsonCount(1, "entries");
    }
    public function test_profile_shows_followed_companies_and_application_counts(): void
    {
        $candidate = $this->user();
        $job = $this->job($this->user("employer"));
        DB::table("company_follows")->insert(["user_id" => $candidate->id, "company_id" => $job->company_id]);
        $cv = Resume::create(["user_id" => $candidate->id, "filename" => "cv.txt", "path" => "cv.txt", "status" => "ready"]);
        Application::create([
            "user_id" => $candidate->id,
            "job_post_id" => $job->id,
            "resume_id" => $cv->id,
            "analysis_snapshot" => [],
        ]);
        $this->as($candidate)
            ->getJson("/api/profile")
            ->assertOk()
            ->assertJsonPath("stats.following_companies", 1)
            ->assertJsonPath("stats.applications", 1);
    }
    public function test_job_filters_and_role_ownership(): void
    {
        $employer = $this->user("employer");
        $this->job($employer);
        $this->as($this->user())
            ->deleteJson("/api/jobs/1")
            ->assertMethodNotAllowed();
        $this
            ->getJson("/api/jobs?q=kotlin&workplace=remote&salary_min=150")
            ->assertOk()
            ->assertJsonCount(1, "data");
        $this->getJson("/api/jobs?workplace=on_site")
            ->assertOk()
            ->assertJsonCount(0, "data");
    }
    public function test_application_snapshot_and_notifications(): void
    {
        Http::fake([
            "*" => Http::response([
                "score" => 95,
                "matched_skills" => ["Kotlin"],
                "missing_skills" => [],
            ]),
        ]);
        $employer = $this->user("employer");
        $job = $this->job($employer);
        $u = $this->user();
        $cv = Resume::create([
            "user_id" => $u->id,
            "filename" => "cv.txt",
            "path" => "private.txt",
            "status" => "ready",
            "text" => "secret",
            "analysis" => ["skills" => ["Kotlin"], "experience_years" => 2],
        ]);
        $u->update(["selected_resume_id" => $cv->id]);
        $id = $this->as($u)
            ->postJson("/api/jobs/" . $job->id . "/apply")
            ->assertCreated()
            ->json("id");
        $this->postJson("/api/jobs/" . $job->id . "/apply")->assertConflict();
        $this->getJson("/api/notifications")
            ->assertOk()
            ->assertJsonCount(1, "data");
        $this->getJson("/api/resumes/" . $cv->id)
            ->assertJsonMissingPath("path")
            ->assertJsonMissingPath("text");
        $this->assertDatabaseHas("user_notifications", [
            "user_id" => $employer->id,
            "type" => "applicants",
        ]);
        $this->deleteJson("/api/resumes/" . $cv->id)
            ->assertConflict();
        $this->getJson("/api/applications/" . $id)->assertJsonPath(
            "analysis_snapshot.score",
            95,
        );
    }
    public function test_conversation_and_attachment_access_are_scoped(): void
    {
        $u = $this->user();
        $e = $this->user("employer");
        $stranger = $this->user();
        $c = $this->as($u)
            ->postJson("/api/conversations", ["user_id" => $e->id])
            ->assertOk()
            ->json("id");
        $this->postJson("/api/conversations/" . $c . "/messages", [
            "body" => "Hello",
        ])->assertCreated();
        $this->as($stranger)
            ->getJson("/api/conversations/" . $c . "/messages")
            ->assertForbidden();
        $cv = Resume::create([
            "user_id" => $stranger->id,
            "filename" => "private.txt",
            "path" => "private",
            "status" => "ready",
        ]);
        $this->as($u)
            ->postJson("/api/conversations/" . $c . "/messages", [
                "resume_id" => $cv->id,
            ])
            ->assertForbidden();
        $this->as($u)
            ->getJson("/api/conversations/" . $c . "/messages")
            ->assertOk()
            ->assertJsonCount(1, "data");
    }
    public function test_follow_and_like_are_idempotent(): void
    {
        $u = $this->user();
        $e = $this->user("employer");
        $job = $this->job($e);
        $this->as($u);
        for ($i = 0; $i < 2; $i++) {
            $this->putJson("/api/companies/" . $job->company_id . "/follow", [
                "following" => true,
            ])->assertOk();
        }
        $this->assertDatabaseCount("company_follows", 1);
        $id = $this->postJson("/api/posts", [
            "title" => "Advice",
            "body" => "Useful tips",
        ])
            ->assertCreated()
            ->json("id");
        for ($i = 0; $i < 2; $i++) {
            $this->putJson("/api/posts/" . $id . "/like", [
                "liked" => true,
            ])->assertOk();
        }
        $this->getJson("/api/posts")->assertJsonPath("data.0.likes_count", 1);
    }
    public function test_locked_user_cannot_read_profile(): void
    {
        $u = $this->user();
        $this->as($u);
        $u->update(["is_active" => false]);
        $this->getJson("/api/profile")->assertForbidden();
    }
    public function test_password_change_requires_current_password_and_revokes_other_tokens(): void
    {
        $u = $this->user();
        $u->createToken("old-device");
        $this->as($u);
        $this->putJson("/api/password", [
            "current_password" => "wrong",
            "password" => "newpassword",
            "password_confirmation" => "newpassword",
        ])->assertUnprocessable();
        $this->putJson("/api/password", [
            "current_password" => "password123",
            "password" => "newpassword",
            "password_confirmation" => "newpassword",
        ])->assertOk();
        $this->assertEquals(1, $u->tokens()->count());
    }
}
