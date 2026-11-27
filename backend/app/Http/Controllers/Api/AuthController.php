<?php
namespace App\Http\Controllers\Api;
use App\Models\User;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Hash;
use Illuminate\Support\Str;
/** The mobile API is for candidates only; employers and admins use the web portal. */
class AuthController
{
    public function register(Request $r)
    {
        $r->merge(["email" => Str::lower((string) $r->input("email"))]);
        $v = $r->validate([
            "name" => "required|string|max:120",
            "email" => "required|email|max:255|unique:users",
            "password" => "required|string|min:8",
            "role" => "sometimes|in:candidate",
        ]);
        $user = User::create(["role" => "candidate"] + $v);
        return response()->json(
            [
                "user" => $user,
                "token" => $user->createToken("android")->plainTextToken,
            ],
            201,
        );
    }
    public function login(Request $r)
    {
        $v = $r->validate([
            "email" => "required|email",
            "password" => "required",
        ]);
        $u = User::where("email", Str::lower($v["email"]))->first();
        if (!$u || !Hash::check($v["password"], $u->password)) {
            return response()->json(
                ["message" => "Thông tin đăng nhập không hợp lệ"],
                401,
            );
        }
        // Only said after the password matched, so it does not reveal which emails exist.
        if (!$u->is_active) {
            return response()->json(
                ["message" => "Tài khoản đã bị khoá. Vui lòng liên hệ quản trị viên."],
                403,
            );
        }
        if ($u->role !== "candidate") {
            return response()->json(
                [
                    "message" =>
                        "Tài khoản nhà tuyển dụng/quản trị vui lòng đăng nhập trên web.",
                ],
                403,
            );
        }
        return [
            "user" => $u,
            "token" => $u->createToken("android")->plainTextToken,
        ];
    }
    public function logout(Request $r)
    {
        $r->user()->currentAccessToken()?->delete();
        return ["message" => "Đã đăng xuất"];
    }
    public function me(Request $r)
    {
        return $r->user();
    }
    public function update(Request $r)
    {
        $v = $r->validate([
            "name" => "sometimes|required|string|max:120",
            "summary" => "nullable|string|max:5000",
            "location" => "nullable|string|max:120",
            "discoverable" => "boolean",
        ]);
        $wasDiscoverable = $r->user()->discoverable;
        $r->user()->update($v);
        // RS-15: tell employers when a candidate becomes findable.
        if (!$wasDiscoverable && $r->user()->discoverable) {
            \App\Jobs\NotifyEmployersOfTalent::dispatch($r->user()->id);
        }
        return $r->user();
    }
}
