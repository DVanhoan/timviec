<?php
namespace Tests\Feature\Web;
use App\Models\{Application, Company, JobPost, Resume, User};
use Illuminate\Foundation\Testing\RefreshDatabase;
use Illuminate\Http\UploadedFile;
use Illuminate\Support\Facades\{DB, Http, Storage};
use Tests\TestCase;
class EmployerPortalTest extends TestCase
{
    use RefreshDatabase;
    private function user(string $role, string $name = "Tester"): User
    {
        return User::create([
            "name" => $name,
            "email" => uniqid() . "@example.test",
            "password" => "password123",
            "role" => $role,
        ]);
    }
    private function employer(): User
    {
        $u = $this->user("employer", "Boss");
        Company::create(["user_id" => $u->id, "name" => "Acme " . $u->id]);
        return $u;
    }
    private function jobForm(array $overrides = []): array
    {
        return $overrides + [
            "title" => "Kotlin Engineer",
            "description" => "Build Android apps",
            "skills" => "Kotlin, Android ,Git,Kotlin",
            "location" => "Da Nang",
            "employment_type" => "full_time",
            "workplace" => "remote",
            "category" => "Technology",
            "level" => "Junior",
            "experience_years" => "1",
            "salary_min" => "",
            "salary_max" => "",
            "currency" => "VND",
            "is_active" => "1",
        ];
    }
    /** Candidate with a ready CV applies through the mobile API. */
    private function applyAsCandidate(JobPost $job): array
    {
        Storage::fake("local");
        Storage::disk("local")->put("resumes/cv.txt", "CV body");
        $candidate = $this->user("candidate", "Minh Anh");
        $cv = Resume::create([
            "user_id" => $candidate->id,
            "filename" => "minh-anh.txt",
            "path" => "resumes/cv.txt",
            "status" => "ready",
            "analysis" => ["skills" => ["Kotlin"], "experience_years" => 2],
        ]);
        $candidate->update(["selected_resume_id" => $cv->id]);
        $id = $this
            ->withToken($candidate->createToken("app")->plainTextToken)
            ->postJson("/api/jobs/" . $job->id . "/apply")
            ->assertCreated()
            ->json("id");
        $this->app["auth"]->forgetGuards();
        $this->withoutToken();
        return [$candidate, Application::findOrFail($id)];
    }
    public function test_employer_creates_and_edits_own_job_only(): void
    {
        $employer = $this->employer();
        $this->actingAs($employer)
            ->post("/employer/jobs", $this->jobForm())
            ->assertRedirect();
        $job = JobPost::firstOrFail();
        $this->assertSame(["Kotlin", "Android", "Git"], $job->skills);
        $this->assertNull($job->salary_min);
        $this->post("/employer/jobs", $this->jobForm(["salary_max" => "99999999999"]))
            ->assertSessionHasErrors("salary_max");
        $this->put("/employer/jobs/" . $job->id, $this->jobForm(["title" => "Senior Kotlin"]))
            ->assertRedirect(route("employer.jobs.index"));
        $this->assertSame("Senior Kotlin", $job->fresh()->title);
        $this->post("/employer/jobs/" . $job->id . "/toggle");
        $this->assertFalse($job->fresh()->is_active);
        $this->get("/employer/jobs")->assertOk()->assertSee("Senior Kotlin");

        $other = $this->employer();
        $this->actingAs($other)
            ->get("/employer/jobs/" . $job->id . "/edit")
            ->assertForbidden();
        $this->get("/employer/jobs/" . $job->id . "/applicants")->assertForbidden();
        $this->post("/employer/jobs/" . $job->id . "/toggle")->assertForbidden();
    }
    public function test_review_download_and_chat_with_applicant(): void
    {
        Http::fake([
            "*" => Http::response([
                "score" => 88,
                "matched_skills" => ["Kotlin"],
                "missing_skills" => ["Git"],
            ]),
        ]);
        $employer = $this->employer();
        $job = Company::where("user_id", $employer->id)->first()->jobs()->create([
            "title" => "Kotlin Engineer",
            "description" => "Android",
            "skills" => ["Kotlin", "Git"],
            "location" => "Da Nang",
            "employment_type" => "full_time",
            "experience_years" => 1,
        ]);
        [$candidate, $application] = $this->applyAsCandidate($job);

        $this->actingAs($employer);
        $this->get("/employer")->assertOk()->assertSee("Minh Anh");
        $this->get("/employer/jobs/" . $job->id . "/applicants")
            ->assertOk()
            ->assertSee("Minh Anh")
            ->assertSee("88");
        $this->get("/employer/applications/" . $application->id)
            ->assertOk()
            ->assertSee("Vào danh sách ngắn");

        $url = "/employer/applications/" . $application->id;
        $this->patch($url, ["status" => "hired"])->assertSessionHasErrors("status");
        $this->patch($url, ["status" => "shortlisted"])->assertRedirect();
        $this->patch($url, ["status" => "hired"])->assertRedirect();
        $this->assertSame("hired", $application->fresh()->status);
        $this->assertDatabaseHas("user_notifications", [
            "user_id" => $candidate->id,
            "body" => "Trạng thái: Đã tuyển",
        ]);

        $this->get($url . "/resume")->assertOk()->assertDownload("minh-anh.txt");

        $this->post($url . "/message")->assertRedirect();
        $conversation = DB::table("conversations")->first();
        $this->assertSame($candidate->id, $conversation->candidate_id);
        $this->post("/employer/conversations/" . $conversation->id . "/messages", [
            "body" => "Chào bạn, mời phỏng vấn",
        ])->assertRedirect();
        $this->get("/employer/conversations/" . $conversation->id)
            ->assertOk()
            ->assertSee("mời phỏng vấn");
        $this->get("/employer/conversations/" . $conversation->id . "/messages?after=999999")
            ->assertOk()
            ->assertDontSee("mời phỏng vấn");

        $this->app["auth"]->forgetGuards();
        $this->withToken($candidate->createToken("app")->plainTextToken)
            ->getJson("/api/conversations/" . $conversation->id . "/messages")
            ->assertOk()
            ->assertJsonPath("data.0.body", "Chào bạn, mời phỏng vấn");
    }
    public function test_other_employer_cannot_touch_application(): void
    {
        Http::fake(["*" => Http::response(["score" => 50])]);
        $employer = $this->employer();
        $job = Company::where("user_id", $employer->id)->first()->jobs()->create([
            "title" => "Job",
            "description" => "D",
            "skills" => ["Kotlin"],
            "location" => "Hue",
            "employment_type" => "full_time",
            "experience_years" => 0,
        ]);
        [, $application] = $this->applyAsCandidate($job);
        $url = "/employer/applications/" . $application->id;
        $this->actingAs($this->employer());
        $this->get($url)->assertForbidden();
        $this->get($url . "/resume")->assertForbidden();
        $this->patch($url, ["status" => "rejected"])->assertForbidden();
        $this->post($url . "/message")->assertForbidden();
        $this->assertSame("submitted", $application->fresh()->status);
    }
    public function test_company_profile_photos_and_posts(): void
    {
        Storage::fake("local");
        $employer = $this->employer();
        $this->actingAs($employer)
            ->put("/employer/company", ["name" => "Acme Labs", "website" => "not a url"])
            ->assertSessionHasErrors("website");
        $this->put("/employer/company", ["name" => "Acme Labs", "location" => "Hue"])
            ->assertRedirect();
        $this->assertDatabaseHas("companies", ["name" => "Acme Labs", "location" => "Hue"]);
        $this->post("/employer/company/photos", [
            "file" => UploadedFile::fake()->image("office.jpg"),
        ])->assertRedirect();
        $photo = DB::table("company_photos")->first();
        $this->get("/files/company-photos/" . $photo->id)->assertOk();
        $this->delete("/employer/company/photos/" . $photo->id)->assertRedirect();
        $this->assertDatabaseCount("company_photos", 0);

        $this->post("/employer/posts", [
            "title" => "Chúng tôi đang tuyển",
            "body" => "Gửi CV qua Jobspot",
            "file" => UploadedFile::fake()->image("banner.png"),
        ])->assertRedirect();
        $post = DB::table("posts")->first();
        $this->assertNotNull($post->image);
        $this->post("/employer/posts/" . $post->id . "/comments", ["body" => "Cảm ơn"])
            ->assertRedirect();
        $this->get("/employer/posts/" . $post->id)->assertOk()->assertSee("Cảm ơn");

        $this->actingAs($this->employer())
            ->delete("/employer/posts/" . $post->id)
            ->assertForbidden();
    }
}
