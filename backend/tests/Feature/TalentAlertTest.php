<?php
namespace Tests\Feature;
use Tests\TestCase;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Illuminate\Http\Client\Request as HttpRequest;
use Illuminate\Support\Facades\Http;
use App\Models\{Application, Company, JobPost, Resume, User, UserNotification};
/** docs/ba/08-recruitment.md RS-15 / RB-17: employers hear about newly findable candidates who fit their jobs. */
class TalentAlertTest extends TestCase
{
    use RefreshDatabase;
    protected function setUp(): void
    {
        parent::setUp();
        Http::fake(fn(HttpRequest $req) => Http::response(collect($req["jobs"])->map(function ($j) use ($req) {
            $need = $j["skills"];
            $hit = array_intersect($need, $req["candidate"]["skills"]);
            return ["score" => $need ? round(100 * count($hit) / count($need), 1) : null, "matched_skills" => array_values($hit), "missing_skills" => []];
        })->all()));
    }
    private function user(string $role, array $over = []): User
    {
        return User::create($over + ["name" => "Tester", "email" => uniqid() . "@example.com", "password" => "password123", "role" => $role]);
    }
    private function job(User $employer, array $skills, array $over = []): JobPost
    {
        $company = Company::firstOrCreate(["user_id" => $employer->id], ["name" => "C" . $employer->id]);
        return JobPost::create($over + [
            "company_id" => $company->id, "title" => "Job " . implode(" ", $skills), "description" => "x",
            "skills" => $skills, "location" => "Đà Nẵng", "employment_type" => "full_time", "experience_years" => 1,
        ]);
    }
    private function candidate(array $skills): User
    {
        $u = $this->user("candidate", ["name" => "Thịnh"]);
        $cv = Resume::create(["user_id" => $u->id, "filename" => "cv.txt", "path" => "cv.txt", "status" => "ready",
            "analysis" => ["skills" => $skills, "experience_years" => 3]]);
        $u->update(["selected_resume_id" => $cv->id]);
        return $u;
    }
    private function turnOn(User $u)
    {
        $this->app["auth"]->forgetGuards();
        return $this->withToken($u->createToken("t")->plainTextToken)->putJson("/api/me", ["discoverable" => true]);
    }

    public function test_each_employer_hears_once_about_their_best_matching_job(): void
    {
        $a = $this->user("employer");
        $b = $this->user("employer");
        $c = $this->user("employer");
        $aBest = $this->job($a, ["Docker", "Kubernetes"]);           // 100
        $this->job($a, ["Docker", "Kubernetes", "AWS"]);              // 66.7: same employer, not the best
        $bJob = $this->job($b, ["Docker", "Linux", "Kubernetes", "AWS"]); // 75
        $this->job($c, ["Kotlin"]);                                    // 0: below the threshold
        $this->job($c, ["Docker"], ["is_active" => false]);            // closed
        $applied = $this->job($c, ["Docker", "Kubernetes"]);           // already applied
        $u = $this->candidate(["Docker", "Kubernetes", "Linux"]);
        Application::create(["user_id" => $u->id, "job_post_id" => $applied->id, "resume_id" => $u->selected_resume_id, "analysis_snapshot" => []]);

        $this->turnOn($u)->assertOk();
        $notes = UserNotification::where("type", "talent")->get();
        $this->assertEqualsCanonicalizing([$a->id, $b->id], $notes->pluck("user_id")->all());
        $this->assertSame($aBest->id, $notes->firstWhere("user_id", $a->id)->target_id);
        $this->assertSame("Thịnh khớp 75/100 với " . $bJob->title, $notes->firstWhere("user_id", $b->id)->body);
        // Off and on again: no repeat for the same (candidate, job).
        $this->withToken($u->createToken("t")->plainTextToken)->putJson("/api/me", ["discoverable" => false]);
        $this->turnOn($u);
        $this->assertSame(2, UserNotification::where("type", "talent")->count());
        // The web notification opens the talent search for that job.
        $id = $notes->firstWhere("user_id", $a->id)->id;
        $this->app["auth"]->forgetGuards();
        $this->actingAs($a)->get(route("notifications.open", $id))->assertRedirect(route("employer.jobs.candidates", $aBest));
    }
    public function test_hidden_or_cv_less_candidates_trigger_nothing(): void
    {
        $this->job($this->user("employer"), ["Docker"]);
        $noCv = $this->user("candidate");
        $this->turnOn($noCv)->assertOk();
        $hidden = $this->candidate(["Docker"]);
        $this->app["auth"]->forgetGuards();
        $this->withToken($hidden->createToken("t")->plainTextToken)->putJson("/api/me", ["name" => "Ẩn"])->assertOk();
        $this->assertSame(0, UserNotification::where("type", "talent")->count());
    }
}
