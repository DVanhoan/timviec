<?php
namespace App\Models;
use Illuminate\Database\Eloquent\Model;
class UserNotification extends Model
{
    protected $guarded = ["id"];
    protected function casts(): array
    {
        return ["read_at" => "datetime"];
    }
    public static function deliver(
        int $userId,
        string $title,
        string $body,
        string $type,
        ?int $targetId = null,
    ): void {
        $user = User::find($userId);
        if ($user && ($user->preferences["notifications"] ?? true)) {
            static::create([
                "user_id" => $userId,
                "title" => $title,
                "body" => $body,
                "type" => $type,
                "target_id" => $targetId,
            ]);
        }
    }
}
