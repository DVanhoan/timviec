<?php
namespace App\Http\Controllers\Api;
use App\Models\User;
use App\Services\PasswordResetService;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\{Cache, Hash, Http};
use Illuminate\Support\Str;
use Firebase\JWT\{JWT, JWK};
class AccountController
{
    public function password(Request $r)
    {
        $v = $r->validate([
            "current_password" => "required|string",
            "password" => "required|string|min:8|confirmed",
        ]);
        abort_unless(
            Hash::check($v["current_password"], $r->user()->password),
            422,
            "Mật khẩu hiện tại không đúng.",
        );
        $r->user()->update(["password" => $v["password"]]);
        $current = $r->user()->currentAccessToken()?->id;
        $r->user()->tokens()->where("id", "!=", $current)->delete();
        return ["message" => "Đã đổi mật khẩu"];
    }
    public function forgot(Request $r, PasswordResetService $resets)
    {
        $v = $r->validate(["email" => "required|email|max:255"]);
        $resets->sendCode($v["email"]);
        return [
            "message" => "Nếu email tồn tại, mã đặt lại mật khẩu đã được gửi.",
        ];
    }
    public function reset(Request $r, PasswordResetService $resets)
    {
        $v = $r->validate([
            "email" => "required|email",
            "code" => "required|digits:8",
            "password" => "required|string|min:8|confirmed",
        ]);
        $resets->reset($v["email"], $v["code"], $v["password"]);
        return ["message" => "Đã đặt lại mật khẩu"];
    }
    public function google(Request $r)
    {
        $v = $r->validate(["id_token" => "required|string|max:10000"]);
        $audience = config("services.google.client_id");
        abort_unless($audience, 503, "Chưa cấu hình Google Sign-In.");
        try {
            $keys = Cache::remember(
                "google-jwks",
                3600,
                fn() => Http::timeout(10)
                    ->get("https://www.googleapis.com/oauth2/v3/certs")
                    ->throw()
                    ->json(),
            );
            $claims = JWT::decode($v["id_token"], JWK::parseKeySet($keys));
        } catch (\Throwable $e) {
            abort(401, "Google token không hợp lệ.");
        }
        abort_unless(
            in_array($claims->iss ?? "", [
                "accounts.google.com",
                "https://accounts.google.com",
            ]) &&
                ($claims->aud ?? "") === $audience &&
                ($claims->email_verified ?? false) === true &&
                !empty($claims->sub) &&
                !empty($claims->email),
            401,
        );
        $user = User::where("google_id", $claims->sub)->first();
        if (!$user) {
            // Do not silently link an existing password account.
            abort_if(
                User::where("email", $claims->email)->exists(),
                409,
                "Email đã có tài khoản. Vui lòng đăng nhập bằng mật khẩu.",
            );
            $user = User::create([
                "google_id" => $claims->sub,
                "email" => $claims->email,
                "name" => $claims->name ?? "Ứng viên",
                "password" => Str::random(40),
                "role" => "candidate",
            ]);
        }
        abort_unless($user->is_active, 403);
        return [
            "user" => $user,
            "token" => $user->createToken("android")->plainTextToken,
        ];
    }
}
