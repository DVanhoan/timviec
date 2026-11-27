<?php
namespace Tests\Feature;
use Tests\TestCase;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Illuminate\Http\Client\Request as HttpRequest;
use Illuminate\Support\Facades\{Http, Storage};
use App\Models\{Application, Resume, User};
/** php artisan app:demo builds the recruitment demo (docs/ba/08-recruitment.md, mục 5). */
class DemoDataTest extends TestCase
{
    use RefreshDatabase;
    public function test_demo_command_seeds_candidates_and_every_status_idempotently(): void
    {
        Storage::fake("local");
        Http::fake(fn(HttpRequest $req) => Http::response(match (true) {
            str_ends_with($req->url(), "/v1/parse") => ["text" => "cv", "analysis" => ["skills" => ["Kotlin", "Android"], "experience_years" => 3]],
            default => ["score" => 80, "matched_skills" => ["Kotlin"], "missing_skills" => []],
        }));
        $this->artisan("app:demo")->assertSuccessful();
        $this->assertSame(10, User::where("email", "like", "ungvien.%")->where("discoverable", true)->count());
        $this->assertSame(10, Resume::where("status", "ready")->count());
        $statuses = Application::pluck("status")->unique()->sort()->values()->all();
        $this->assertEqualsCanonicalizing(["hired", "interview", "rejected", "reviewing", "shortlisted", "submitted"], $statuses);
        $interview = Application::where("status", "interview")->firstOrFail();
        $this->assertTrue($interview->interview_at->isFuture());
        $this->assertSame("09:30", $interview->interview_at->vn()->format("H:i"));
        $this->assertSame(0, \App\Models\JobPost::where("is_active", true)->whereNull("deadline")->count());
        $this->assertTrue(User::where("email", "ungvien.android@jobspot.test")->first()->job_preferences["alert"]);
        $count = Application::count();
        $this->artisan("app:demo")->assertSuccessful();
        $this->assertSame($count, Application::count());
    }
}
