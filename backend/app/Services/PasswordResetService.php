<?php
namespace App\Services;
use App\Models\User;
use Illuminate\Support\Facades\{DB, Hash, Mail, RateLimiter};
use Illuminate\Support\Str;
use Illuminate\Validation\ValidationException;
/** One 8-digit code flow shared by the Android app and the web portal. */
class PasswordResetService
{
    public function sendCode(string $email): void
    {
        $email = Str::lower($email);
        $key = "reset-send:" . hash("sha256", $email);
        abort_if(
            RateLimiter::tooManyAttempts($key, 1),
            429,
            "Vui lòng chờ một phút.",
        );
        RateLimiter::hit($key, 60);
        if (!User::where("email", $email)->where("is_active", true)->exists()) {
            return;
        }
        $code = (string) random_int(10000000, 99999999);
        DB::table("password_reset_tokens")->updateOrInsert(
            ["email" => $email],
            ["token" => Hash::make($code), "created_at" => now()],
        );
        Mail::raw(
            "Mã đặt lại mật khẩu CareerUp: $code\nMã có hiệu lực 15 phút. Nếu không yêu cầu, hãy bỏ qua email này.",
            fn($m) => $m->to($email)->subject("CareerUp — Đặt lại mật khẩu"),
        );
    }
    public function reset(string $email, string $code, string $password): void
    {
        $email = Str::lower($email);
        $key = "reset-verify:" . hash("sha256", $email);
        abort_if(
            RateLimiter::tooManyAttempts($key, 5),
            429,
            "Quá nhiều lần thử. Vui lòng thử lại sau 15 phút.",
        );
        RateLimiter::hit($key, 900);
        DB::transaction(function () use ($email, $code, $password) {
            $token = DB::table("password_reset_tokens")
                ->where("email", $email)
                ->lockForUpdate()
                ->first();
            if (
                !$token ||
                !\Carbon\Carbon::parse($token->created_at)
                    ->addMinutes(15)
                    ->isFuture() ||
                !Hash::check($code, $token->token)
            ) {
                throw ValidationException::withMessages([
                    "code" => "Mã không hợp lệ hoặc đã hết hạn.",
                ]);
            }
            $user = User::where("email", $email)->firstOrFail();
            $user->update(["password" => $password]);
            $user->tokens()->delete();
            DB::table("password_reset_tokens")
                ->where("email", $email)
                ->delete();
        });
        RateLimiter::clear($key);
    }
}
