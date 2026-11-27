<?php
namespace App\Http\Controllers\Api;
use App\Models\User;
use App\Services\ConversationService;
use Illuminate\Http\Request;
class ConversationController
{
    public function __construct(private ConversationService $chats) {}
    public function index(Request $r)
    {
        return $this->chats->list($r->user());
    }
    public function start(Request $r)
    {
        $v = $r->validate(["user_id" => "required|integer|exists:users,id"]);
        return $this->chats->start($r->user(), User::findOrFail($v["user_id"]));
    }
    public function messages(Request $r, int $conversation)
    {
        $this->chats->find($r->user(), $conversation);
        $r->validate(["q" => "nullable|string|max:200"]);
        $this->chats->markRead($r->user(), $conversation);
        return $this->chats
            ->messages($conversation, $r->input("q"))
            ->orderByDesc("messages.id")
            ->paginate(50);
    }
    public function send(Request $r, int $conversation)
    {
        $c = $this->chats->find($r->user(), $conversation);
        $v = $r->validate([
            "body" => "nullable|required_without:resume_id|string|max:5000",
            "resume_id" =>
                "nullable|required_without:body|integer|exists:resumes,id",
        ]);
        return response()->json(
            $this->chats->send(
                $r->user(),
                $c,
                $v["body"] ?? null,
                $v["resume_id"] ?? null,
            ),
            201,
        );
    }
    public function archive(Request $r, int $conversation)
    {
        $this->chats->archive(
            $r->user(),
            $this->chats->find($r->user(), $conversation),
        );
        return response()->noContent();
    }
}
