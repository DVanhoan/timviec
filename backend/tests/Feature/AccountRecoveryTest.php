<?php
namespace Tests\Feature;
use App\Models\{Company, JobPost, Resume, User};
use Illuminate\Foundation\Testing\RefreshDatabase;
use Illuminate\Http\Client\ConnectionException;
use Illuminate\Support\Facades\{DB, Hash, Http, Mail};
use Tests\TestCase;
class AccountRecoveryTest extends TestCase
{
    use RefreshDatabase;
    private function candidate(): User
    {
        return User::create([
            "name" => "Candidate",
            "email" => "candidate@example.test",
            "password" => "old-password",
            "role" => "candidate",
        ]);
    }
    public function test_reset_code_is_hashed_single_use_and_revokes_sessions(): void
    {
        $user = $this->candidate();
        $user->createToken("old-session");
        $code = "";
        Mail::shouldReceive("raw")
            ->once()
            ->withArgs(function ($body, $callback) use (&$code) {
                preg_match("/\b\d{8}\b/", $body, $matches);
                $code = $matches[0];
                return is_callable($callback);
            });
        $this->postJson("/api/forgot-password", [
            "email" => $user->email,
        ])->assertOk();
        $record = DB::table("password_reset_tokens")
            ->where("email", $user->email)
            ->first();
        $this->assertNotSame($code, $record->token);
        $this->assertTrue(Hash::check($code, $record->token));
        $body = [
            "email" => $user->email,
            "code" => $code,
            "password" => "new-password",
            "password_confirmation" => "new-password",
        ];
        $this->postJson("/api/reset-password", $body)->assertOk();
        $this->assertTrue(
            Hash::check("new-password", $user->fresh()->password),
        );
        $this->assertSame(0, $user->tokens()->count());
        $this->postJson("/api/reset-password", $body)->assertUnprocessable();
    }
    public function test_expired_reset_does_not_change_password(): void
    {
        $user = $this->candidate();
        DB::table("password_reset_tokens")->insert([
            "email" => $user->email,
            "token" => Hash::make("12345678"),
            "created_at" => now()->subMinutes(16),
        ]);
        $this->postJson("/api/reset-password", [
            "email" => $user->email,
            "code" => "12345678",
            "password" => "new-password",
            "password_confirmation" => "new-password",
        ])->assertUnprocessable();
        $this->assertTrue(
            Hash::check("old-password", $user->fresh()->password),
        );
    }
    public function test_ai_connection_failure_does_not_create_application(): void
    {
        Http::fake(fn() => throw new ConnectionException("AI offline"));
        $candidate = $this->candidate();
        $employer = User::create([
            "name" => "Employer",
            "email" => "employer@example.test",
            "password" => "employer-password",
            "role" => "employer",
        ]);
        $company = Company::create([
            "user_id" => $employer->id,
            "name" => "Company",
        ]);
        $job = JobPost::create([
            "company_id" => $company->id,
            "title" => "Kotlin Engineer",
            "description" => "Build Android applications",
            "skills" => ["Kotlin"],
            "location" => "Da Nang",
            "employment_type" => "full_time",
            "experience_years" => 1,
        ]);
        $resume = Resume::create([
            "user_id" => $candidate->id,
            "filename" => "cv.txt",
            "path" => "private.txt",
            "status" => "ready",
            "analysis" => ["skills" => ["Kotlin"]],
        ]);
        $candidate->update(["selected_resume_id" => $resume->id]);
        $this->withToken($candidate->createToken("test")->plainTextToken)
            ->postJson("/api/jobs/" . $job->id . "/apply")
            ->assertStatus(503);
        $this->assertDatabaseCount("applications", 0);
    }
    public function test_google_requires_configured_client_id(): void
    {
        config(["services.google.client_id" => null]);
        $this->postJson("/api/auth/google", [
            "id_token" => "not-a-google-token",
        ])->assertStatus(503);
        $this->assertDatabaseCount("users", 0);
    }
}
