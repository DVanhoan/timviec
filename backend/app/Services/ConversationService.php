<?php
namespace App\Services;
use App\Models\{Resume, User, UserNotification};
use Illuminate\Support\Facades\DB;
class ConversationService
{
    public function find(User $user, int $id): object
    {
        $c = DB::table("conversations")->find($id);
        abort_unless($c, 404);
        abort_unless(
            in_array($user->id, [$c->candidate_id, $c->employer_id], true),
            403,
        );
        return $c;
    }
    public function list(User $user)
    {
        $id = $user->id;
        return DB::table("conversations")
            ->where(
                fn($q) => $q
                    ->where("candidate_id", $id)
                    ->whereNull("candidate_hidden_at")
                    ->orWhere(
                        fn($e) => $e
                            ->where("employer_id", $id)
                            ->whereNull("employer_hidden_at"),
                    ),
            )
            ->latest("updated_at")
            ->get()
            ->map(fn($c) => $this->decorate($c, $id));
    }
    public function decorate(object $c, int $viewerId): object
    {
        $other = User::find(
            $c->candidate_id === $viewerId ? $c->employer_id : $c->candidate_id,
        );
        $c->peer = $other?->only("id", "name", "role");
        $c->last_message = DB::table("messages")
            ->where("conversation_id", $c->id)
            ->latest("id")
            ->first();
        $c->unread_count = DB::table("messages")
            ->where("conversation_id", $c->id)
            ->where("user_id", "!=", $viewerId)
            ->whereNull("read_at")
            ->count();
        return $c;
    }
    public function start(User $me, User $peer): object
    {
        abort_unless(
            $peer->is_active &&
                (($me->role === "candidate" && $peer->role === "employer") ||
                    ($me->role === "employer" && $peer->role === "candidate")),
            422,
            "Hội thoại cần ứng viên và nhà tuyển dụng.",
        );
        $keys = [
            "candidate_id" => $me->role === "candidate" ? $me->id : $peer->id,
            "employer_id" => $me->role === "employer" ? $me->id : $peer->id,
        ];
        // Employer may only contact candidates who applied to one of their jobs
        // or whom they invited to apply (talent search, RS-13).
        if ($me->role === "employer") {
            $invited = DB::table("job_invitations")
                ->where("user_id", $peer->id)
                ->where("employer_id", $me->id)
                ->exists();
            abort_unless(
                $invited || DB::table("applications")
                    ->join(
                        "job_posts",
                        "applications.job_post_id",
                        "=",
                        "job_posts.id",
                    )
                    ->join(
                        "companies",
                        "job_posts.company_id",
                        "=",
                        "companies.id",
                    )
                    ->where("applications.user_id", $peer->id)
                    ->where("companies.user_id", $me->id)
                    ->exists(),
                403,
            );
        }
        DB::table("conversations")->insertOrIgnore(
            $keys + ["created_at" => now(), "updated_at" => now()],
        );
        return DB::table("conversations")->where($keys)->first();
    }
    public function markRead(User $user, int $conversation): void
    {
        DB::table("messages")
            ->where("conversation_id", $conversation)
            ->where("user_id", "!=", $user->id)
            ->whereNull("read_at")
            ->update(["read_at" => now()]);
    }
    public function messages(int $conversation, ?string $search = null)
    {
        return DB::table("messages")
            ->leftJoin("resumes", "messages.resume_id", "=", "resumes.id")
            ->where("conversation_id", $conversation)
            ->when(
                $search,
                fn($q) => $q->whereLike("messages.body", "%" . $search . "%"),
            )
            ->select("messages.*", "resumes.filename as resume_filename");
    }
    public function send(
        User $user,
        object $c,
        ?string $body,
        ?int $resumeId = null,
    ): object {
        if ($resumeId) {
            abort_unless(
                Resume::where("id", $resumeId)
                    ->where("user_id", $user->id)
                    ->where("status", "ready")
                    ->exists(),
                403,
            );
        }
        $id = DB::transaction(function () use ($user, $c, $body, $resumeId) {
            $id = DB::table("messages")->insertGetId([
                "conversation_id" => $c->id,
                "user_id" => $user->id,
                "body" => $body,
                "resume_id" => $resumeId,
                "created_at" => now(),
                "updated_at" => now(),
            ]);
            DB::table("conversations")
                ->where("id", $c->id)
                ->update([
                    "updated_at" => now(),
                    "candidate_hidden_at" => null,
                    "employer_hidden_at" => null,
                ]);
            return $id;
        });
        UserNotification::deliver(
            $c->candidate_id === $user->id ? $c->employer_id : $c->candidate_id,
            "Tin nhắn mới",
            $user->name . " đã gửi tin nhắn.",
            "conversation",
            $c->id,
        );
        return DB::table("messages")->find($id);
    }
    public function archive(User $user, object $c): void
    {
        $column =
            $c->candidate_id === $user->id
                ? "candidate_hidden_at"
                : "employer_hidden_at";
        DB::table("conversations")
            ->where("id", $c->id)
            ->update([$column => now()]);
    }
}
