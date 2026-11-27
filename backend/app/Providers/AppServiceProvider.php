<?php
namespace App\Providers;
use App\Models\UserNotification;
use Illuminate\Support\ServiceProvider;
use Illuminate\Support\Facades\{DB, RateLimiter, View};
use Illuminate\Cache\RateLimiting\Limit;
use Illuminate\Http\Request;
use Illuminate\Pagination\Paginator;
class AppServiceProvider extends ServiceProvider
{
    public function boot(): void
    {
        // Storage and the API use UTC; people read Vietnam time on the portal: $date->vn()->format(...).
        \Carbon\Carbon::macro(
            "vn",
            fn() => $this->copy()->timezone(config("app.display_timezone")),
        );
        RateLimiter::for(
            "auth",
            fn(Request $r) => Limit::perMinute(10)->by($r->ip()),
        );
        RateLimiter::for(
            "api",
            fn(Request $r) => Limit::perMinute(120)->by(
                $r->user()?->id ?? $r->ip(),
            ),
        );
        Paginator::defaultView("partials.pagination");
        View::composer("layouts.app", function ($view) {
            $id = auth()->id();
            $view->with([
                "unreadNotifications" => UserNotification::where("user_id", $id)
                    ->whereNull("read_at")
                    ->count(),
                "unreadMessages" => DB::table("messages")
                    ->join(
                        "conversations",
                        "messages.conversation_id",
                        "=",
                        "conversations.id",
                    )
                    ->where("conversations.employer_id", $id)
                    ->where("messages.user_id", "!=", $id)
                    ->whereNull("messages.read_at")
                    ->count(),
            ]);
        });
    }
}
