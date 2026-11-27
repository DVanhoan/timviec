<?php
namespace Tests\Feature\Web;
use App\Models\{Company, User};
use Illuminate\Foundation\Testing\RefreshDatabase;
use Illuminate\Support\Facades\{DB, Hash};
use Tests\TestCase;
class WebAuthTest extends TestCase
{
    use RefreshDatabase;
    private function user(string $role): User
    {
        return User::create([
            "name" => ucfirst($role),
            "email" => $role . "@example.test",
            "password" => "password123",
            "role" => $role,
        ]);
    }
    public function test_guest_is_redirected_to_login(): void
    {
        $this->get("/employer")->assertRedirect("/login");
        $this->get("/admin")->assertRedirect("/login");
        $this->get("/login")->assertOk()->assertSee("Đăng nhập");
    }
    public function test_candidate_cannot_sign_in_to_portal(): void
    {
        $this->user("candidate");
        $this->post("/login", [
            "email" => "candidate@example.test",
            "password" => "password123",
        ])->assertSessionHasErrors("email");
        $this->assertGuest();
    }
    public function test_employer_and_admin_land_on_their_dashboards(): void
    {
        $this->user("employer");
        $this->user("admin");
        $this->post("/login", [
            "email" => "EMPLOYER@example.test",
            "password" => "password123",
        ])->assertRedirect(route("employer.dashboard"));
        $this->get("/employer")->assertOk();
        $this->get("/admin")->assertForbidden();
        $this->post("/logout")->assertRedirect("/login");
        $this->post("/login", [
            "email" => "admin@example.test",
            "password" => "password123",
        ])->assertRedirect(route("admin.dashboard"));
        $this->get("/admin")->assertOk();
        $this->get("/employer")->assertForbidden();
    }
    public function test_wrong_password_is_rejected(): void
    {
        $this->user("employer");
        $this->post("/login", [
            "email" => "employer@example.test",
            "password" => "wrong-password",
        ])->assertSessionHasErrors("email");
        $this->assertGuest();
    }
    public function test_employer_registration_creates_company(): void
    {
        $this->post("/register", [
            "name" => "Lan",
            "company_name" => "Acme",
            "email" => "Lan@Acme.test",
            "password" => "password123",
            "password_confirmation" => "password123",
        ])->assertRedirect(route("employer.company.edit"));
        $user = User::where("email", "lan@acme.test")->firstOrFail();
        $this->assertSame("employer", $user->role);
        $this->assertAuthenticatedAs($user);
        $this->assertDatabaseHas("companies", [
            "user_id" => $user->id,
            "name" => "Acme",
        ]);
    }
    public function test_locked_account_loses_web_session(): void
    {
        $employer = $this->user("employer");
        $this->actingAs($employer)->get("/employer")->assertOk();
        $employer->update(["is_active" => false]);
        $this->get("/employer")->assertRedirect("/login");
        $this->assertGuest();
    }
    public function test_password_reset_with_emailed_code(): void
    {
        $employer = $this->user("employer");
        DB::table("password_reset_tokens")->insert([
            "email" => $employer->email,
            "token" => Hash::make("12345678"),
            "created_at" => now(),
        ]);
        $body = [
            "email" => $employer->email,
            "code" => "11111111",
            "password" => "brand-new-pass",
            "password_confirmation" => "brand-new-pass",
        ];
        $this->post("/reset-password", $body)->assertSessionHasErrors("code");
        $body["code"] = "12345678";
        $this->post("/reset-password", $body)->assertRedirect("/login");
        $this->assertTrue(
            Hash::check("brand-new-pass", $employer->fresh()->password),
        );
    }
    public function test_forgot_password_redirects_to_code_form(): void
    {
        $this->post("/forgot-password", [
            "email" => "nobody@example.test",
        ])->assertRedirect(
            route("password.reset", ["email" => "nobody@example.test"]),
        );
    }
}
