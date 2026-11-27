<?php
namespace Tests\Feature;
use Tests\TestCase;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Illuminate\Http\Client\Request as HttpRequest;
use Illuminate\Support\Facades\Http;
use App\Models\{Company, JobPost, Resume, User};
/** Core job-finding rules from docs/ba/08-recruitment.md (RB-01, RB-04). */
class JobSearchTest extends TestCase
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
    private function company(): Company
    {
        return Company::create(["user_id" => $this->user("employer")->id, "name" => "Test company"]);
    }
    private function job(Company $c, array $over = []): JobPost
    {
        return JobPost::create($over + [
            "company_id" => $c->id,
            "title" => "Kỹ sư phần mềm",
            "description" => "Phát triển sản phẩm",
            "skills" => ["Kotlin"],
            "location" => "Hue",
            "employment_type" => "full_time",
            "experience_years" => 1,
        ]);
    }
    public function test_search_treats_d_with_stroke_as_d(): void
    {
        // RB-01. SQLite has no accent folding, so only "đ" is exercised here; MySQL's
        // unicode_ci collation folds the other Vietnamese accents.
        $c = $this->company();
        $this->job($c, ["location" => "Đong Da", "title" => "Đoi Data"]);
        $this->job($c, ["location" => "Hue"]);
        $u = $this->as($this->user());
        $u->getJson("/api/jobs?location=dong da")->assertOk()->assertJsonCount(1, "data");
        $u->getJson("/api/jobs?location=Đong")->assertOk()->assertJsonCount(1, "data");
        $u->getJson("/api/jobs?q=doi data")->assertOk()->assertJsonCount(1, "data");
        $u->getJson("/api/jobs?q=100%")->assertOk()->assertJsonCount(0, "data");
    }
    public function test_recommendations_score_every_open_job_in_batches(): void
    {
        // RB-04: more than one AI batch (50 jobs) worth of open jobs, plus a closed one.
        $c = $this->company();
        foreach (range(1, 120) as $i) {
            $this->job($c, ["title" => "Job $i"]);
        }
        $best = $this->job($c, ["title" => "Oldest but best"]);
        $best->forceFill(["created_at" => now()->subYear()])->save();
        $this->job($c, ["title" => "Closed", "is_active" => false]);
        Http::fake(fn(HttpRequest $req) => Http::response(
            collect($req["jobs"])->map(fn($j) => [
                // The service echoes a score; the oldest job is the only perfect match.
                "score" => count($j["skills"]) === 2 ? 99 : 10,
                "matched_skills" => [],
                "missing_skills" => [],
            ])->all(),
        ));
        $best->update(["skills" => ["Kotlin", "Docker"]]);
        $u = $this->user();
        $cv = Resume::create([
            "user_id" => $u->id, "filename" => "cv.txt", "path" => "cv.txt", "status" => "ready",
            "analysis" => ["skills" => ["Kotlin", "Docker"], "experience_years" => 2],
        ]);
        $u->update(["selected_resume_id" => $cv->id]);
        $r = $this->as($u)->getJson("/api/recommendations")->assertOk()->json();
        $this->assertCount(30, $r);
        $this->assertSame("Oldest but best", $r[0]["job"]["title"]);
        $this->assertNotContains("Closed", array_column(array_column($r, "job"), "title"));
        Http::assertSentCount(3); // 121 open jobs -> batches of 50, 50, 21
    }
}
