<?php
namespace Tests\Feature\Web;
use App\Models\{Company, JobPost, User};
use Illuminate\Foundation\Testing\RefreshDatabase;
use Illuminate\Support\Facades\DB;
use Tests\TestCase;
class AdminPortalTest extends TestCase
{
    use RefreshDatabase;
    private function user(string $role): User
    {
        return User::create([
            "name" => ucfirst($role),
            "email" => uniqid() . "@example.test",
            "password" => "password123",
            "role" => $role,
        ]);
    }
    public function test_admin_locks_user_and_revokes_tokens(): void
    {
        $admin = $this->user("admin");
        $candidate = $this->user("candidate");
        $token = $candidate->createToken("app")->plainTextToken;
        $this->actingAs($admin)
            ->get("/admin/users?role=candidate")
            ->assertOk()
            ->assertSee($candidate->email)
            ->assertDontSee($admin->email);
        $this->post("/admin/users/" . $candidate->id . "/toggle")->assertRedirect();
        $this->assertFalse($candidate->fresh()->is_active);
        $this->assertSame(0, $candidate->tokens()->count());
        $this->post("/admin/users/" . $admin->id . "/toggle")->assertSessionHasErrors("user");
        $this->assertTrue($admin->fresh()->is_active);

        $this->app["auth"]->forgetGuards();
        $this->withToken($token)->getJson("/api/me")->assertUnauthorized();
    }
    public function test_admin_closes_jobs_and_moderates_posts(): void
    {
        $admin = $this->user("admin");
        $employer = $this->user("employer");
        $company = Company::create(["user_id" => $employer->id, "name" => "Acme"]);
        $job = JobPost::create([
            "company_id" => $company->id,
            "title" => "Spam job",
            "description" => "x",
            "skills" => ["x"],
            "location" => "x",
            "employment_type" => "full_time",
            "experience_years" => 0,
        ]);
        $post = DB::table("posts")->insertGetId([
            "user_id" => $employer->id,
            "title" => "Spam post",
            "body" => "x",
            "created_at" => now(),
            "updated_at" => now(),
        ]);
        $comment = DB::table("post_comments")->insertGetId([
            "user_id" => $employer->id,
            "post_id" => $post,
            "body" => "Spam comment",
            "created_at" => now(),
            "updated_at" => now(),
        ]);
        $this->actingAs($admin);
        $this->get("/admin")->assertOk();
        $this->get("/admin/jobs")->assertOk()->assertSee("Spam job");
        $this->post("/admin/jobs/" . $job->id . "/toggle")->assertRedirect();
        $this->assertFalse($job->fresh()->is_active);
        $this->get("/admin/posts")->assertOk()->assertSee("Spam comment");
        $this->delete("/admin/comments/" . $comment)->assertRedirect();
        $this->assertDatabaseCount("post_comments", 0);
        $this->delete("/admin/posts/" . $post)->assertRedirect();
        $this->assertDatabaseCount("posts", 0);
    }
    public function test_non_admin_cannot_moderate(): void
    {
        $this->actingAs($this->user("employer"))
            ->get("/admin/users")
            ->assertForbidden();
    }
}
