<?php
namespace App\Http\Controllers\Web;
use App\Models\{Company, User};
use App\Services\PasswordResetService;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\{Auth, DB, Hash};
use Illuminate\Support\Str;
use Illuminate\Validation\ValidationException;
use Symfony\Component\HttpKernel\Exception\HttpException;
/** Web portal sign-in for employers and admins. Candidates use the Android app. */
class AuthController
{
    public static function home(?User $user): string
    {
        return match ($user?->role) {
            "employer" => route("employer.dashboard"),
            "admin" => route("admin.dashboard"),
            default => route("login"),
        };
    }
    public function root(Request $r)
    {
        return redirect(self::home($r->user()));
    }
    public function showLogin()
    {
        return view("auth.login");
    }
    public function login(Request $r)
    {
        $v = $r->validate([
            "email" => "required|email",
            "password" => "required|string",
        ]);
        $user = User::where("email", Str::lower($v["email"]))->first();
        if (!$user || !Hash::check($v["password"], $user->password)) {
            throw ValidationException::withMessages([
                "email" => "Thông tin đăng nhập không hợp lệ.",
            ]);
        }
        // Only said after the password matched, so it does not reveal which emails exist.
        if (!$user->is_active) {
            throw ValidationException::withMessages([
                "email" => "Tài khoản đã bị khoá. Vui lòng liên hệ quản trị viên.",
            ]);
        }
        if (!in_array($user->role, ["employer", "admin"], true)) {
            throw ValidationException::withMessages([
                "email" => "Tài khoản ứng viên vui lòng đăng nhập trên ứng dụng CareerUp.",
            ]);
        }
        Auth::login($user, $r->boolean("remember"));
        $r->session()->regenerate();
        return redirect()->intended(self::home($user));
    }
    public function logout(Request $r)
    {
        Auth::guard("web")->logout();
        $r->session()->invalidate();
        $r->session()->regenerateToken();
        return redirect()->route("login");
    }
    public function showRegister()
    {
        return view("auth.register");
    }
    public function register(Request $r)
    {
        $r->merge(["email" => Str::lower((string) $r->input("email"))]);
        $v = $r->validate([
            "name" => "required|string|max:120",
            "company_name" => "required|string|max:150",
            "email" => "required|email|max:255|unique:users",
            "password" => "required|string|min:8|confirmed",
        ]);
        $user = DB::transaction(function () use ($v) {
            $user = User::create([
                "name" => $v["name"],
                "email" => $v["email"],
                "password" => $v["password"],
                "role" => "employer",
            ]);
            Company::create([
                "user_id" => $user->id,
                "name" => $v["company_name"],
            ]);
            return $user;
        });
        Auth::login($user);
        $r->session()->regenerate();
        return redirect()
            ->route("employer.company.edit")
            ->with("status", "Chào mừng! Hãy hoàn thiện hồ sơ công ty.");
    }
    public function showForgot()
    {
        return view("auth.forgot");
    }
    public function forgot(Request $r, PasswordResetService $resets)
    {
        $v = $r->validate(["email" => "required|email|max:255"]);
        $this->throttled(fn() => $resets->sendCode($v["email"]), "email");
        return redirect()
            ->route("password.reset", ["email" => Str::lower($v["email"])])
            ->with(
                "status",
                "Nếu email tồn tại, mã đặt lại mật khẩu đã được gửi.",
            );
    }
    public function showReset(Request $r)
    {
        return view("auth.reset", ["email" => $r->query("email")]);
    }
    public function reset(Request $r, PasswordResetService $resets)
    {
        $v = $r->validate([
            "email" => "required|email",
            "code" => "required|digits:8",
            "password" => "required|string|min:8|confirmed",
        ]);
        $this->throttled(
            fn() => $resets->reset($v["email"], $v["code"], $v["password"]),
            "code",
        );
        return redirect()
            ->route("login")
            ->with("status", "Đã đặt lại mật khẩu. Hãy đăng nhập.");
    }
    /** Show rate-limit errors next to the form field instead of a bare 429 page. */
    private function throttled(callable $action, string $field): void
    {
        try {
            $action();
        } catch (HttpException $e) {
            if ($e->getStatusCode() !== 429) {
                throw $e;
            }
            throw ValidationException::withMessages([
                $field => $e->getMessage(),
            ]);
        }
    }
}
