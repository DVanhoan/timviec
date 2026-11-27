<?php
namespace App\Http\Middleware;
use Closure;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Auth;
class ActiveUser
{
    public function handle(Request $request, Closure $next)
    {
        if ($request->user()?->is_active) {
            return $next($request);
        }
        if (!$request->expectsJson() && $request->hasSession()) {
            // A locked account loses its web session immediately.
            Auth::guard("web")->logout();
            $request->session()->invalidate();
            $request->session()->regenerateToken();
            return redirect()
                ->route("login")
                ->withErrors(["email" => "Tài khoản đã bị khóa."]);
        }
        abort(403, "Tài khoản đã bị khóa.");
    }
}
