<?php
namespace App\Http\Controllers\Web;
use App\Models\UserNotification;
use Illuminate\Http\Request;
class NotificationController
{
    public function index(Request $r)
    {
        return view("notifications", [
            "notifications" => UserNotification::where("user_id", $r->user()->id)
                ->latest("id")
                ->paginate(30),
        ]);
    }
    public function open(Request $r, UserNotification $notification)
    {
        abort_unless($notification->user_id === $r->user()->id, 403);
        $notification->update(["read_at" => $notification->read_at ?? now()]);
        $target = $notification->target_id;
        return redirect(
            match ($notification->type) {
                "applicants" => $target
                    ? route("employer.jobs.applicants", $target)
                    : route("employer.jobs.index"),
                "talent" => $target
                    ? route("employer.jobs.candidates", $target)
                    : route("employer.jobs.index"),
                "application" => $target
                    ? route("employer.applications.show", $target)
                    : route("employer.jobs.index"),
                "conversation" => $target
                    ? route("employer.conversations.show", $target)
                    : route("employer.conversations.index"),
                default => route("notifications.index"),
            },
        );
    }
    public function readAll(Request $r)
    {
        UserNotification::where("user_id", $r->user()->id)
            ->whereNull("read_at")
            ->update(["read_at" => now()]);
        return back()->with("status", "Đã đánh dấu tất cả là đã đọc.");
    }
}
