<?php
namespace App\Http\Controllers\Api;
use App\Models\UserNotification;
use Illuminate\Http\Request;
class NotificationController
{
    public function index(Request $r)
    {
        return UserNotification::where("user_id", $r->user()->id)
            ->latest("id")
            ->paginate(30);
    }
    public function readAll(Request $r)
    {
        UserNotification::where("user_id", $r->user()->id)
            ->whereNull("read_at")
            ->update(["read_at" => now()]);
        return ["message" => "Đã đọc tất cả"];
    }
    public function read(Request $r, UserNotification $notification)
    {
        abort_unless($notification->user_id === $r->user()->id, 403);
        $notification->update(["read_at" => now()]);
        return $notification;
    }
    public function delete(Request $r, UserNotification $notification)
    {
        abort_unless($notification->user_id === $r->user()->id, 403);
        $notification->delete();
        return response()->noContent();
    }
}
