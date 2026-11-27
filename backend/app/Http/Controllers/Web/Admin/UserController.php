<?php
namespace App\Http\Controllers\Web\Admin;
use App\Models\User;
use Illuminate\Http\Request;
class UserController
{
    public function index(Request $r)
    {
        $v = $r->validate([
            "q" => "nullable|string|max:120",
            "role" => "nullable|in:candidate,employer,admin",
            "status" => "nullable|in:active,locked",
        ]);
        $like = fn(string $s) => "%" . addcslashes($s, "%_\\") . "%";
        $users = User::query()
            ->when(
                $v["q"] ?? null,
                fn($q, $s) => $q->where(
                    fn($w) => $w
                        ->whereLike("name", $like($s))
                        ->orWhereLike("email", $like($s)),
                ),
            )
            ->when($v["role"] ?? null, fn($q, $role) => $q->where("role", $role))
            ->when(
                $v["status"] ?? null,
                fn($q, $s) => $q->where("is_active", $s === "active"),
            )
            ->orderByDesc("id")
            ->paginate(30)
            ->withQueryString();
        return view("admin.users", ["users" => $users]);
    }
    public function toggle(Request $r, User $user)
    {
        if ($user->id === $r->user()->id) {
            return back()->withErrors([
                "user" => "Không thể khoá chính tài khoản của bạn.",
            ]);
        }
        $user->update(["is_active" => !$user->is_active]);
        if (!$user->is_active) {
            // Revoke mobile tokens; web sessions are rejected by the "active" middleware.
            $user->tokens()->delete();
        }
        return back()->with(
            "status",
            ($user->is_active ? "Đã mở khoá " : "Đã khoá ") . $user->email,
        );
    }
}
