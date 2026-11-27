<?php
namespace App\Http\Controllers\Web\Employer;
use App\Models\{Resume, User};
use App\Services\{ConversationService, ResumeAccess};
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Storage;
class ConversationController
{
    public function __construct(private ConversationService $chats) {}
    public function index(Request $r)
    {
        return view("employer.conversations.index", [
            "conversations" => $this->chats->list($r->user()),
            "active" => null,
        ]);
    }
    public function show(Request $r, int $conversation)
    {
        $c = $this->chats->decorate(
            $this->chats->find($r->user(), $conversation),
            $r->user()->id,
        );
        $this->chats->markRead($r->user(), $conversation);
        return view("employer.conversations.index", [
            "conversations" => $this->chats->list($r->user()),
            "active" => $c,
            "messages" => $this->chats
                ->messages($conversation)
                ->orderByDesc("messages.id")
                ->limit(100)
                ->get()
                ->reverse(),
        ]);
    }
    /** Polled by public/js/chat.js; returns rendered messages newer than ?after. */
    public function poll(Request $r, int $conversation)
    {
        $this->chats->find($r->user(), $conversation);
        $after = (int) $r->query("after", 0);
        $this->chats->markRead($r->user(), $conversation);
        return view("employer.conversations._messages", [
            "messages" => $this->chats
                ->messages($conversation)
                ->where("messages.id", ">", $after)
                ->orderBy("messages.id")
                ->limit(100)
                ->get(),
        ]);
    }
    public function send(Request $r, int $conversation)
    {
        $c = $this->chats->find($r->user(), $conversation);
        $v = $r->validate(["body" => "required|string|max:5000"]);
        $message = $this->chats->send($r->user(), $c, $v["body"]);
        if ($r->expectsJson()) {
            return response()->json(["id" => $message->id], 201);
        }
        return redirect()->route("employer.conversations.show", $conversation);
    }
    public function archive(Request $r, int $conversation)
    {
        $this->chats->archive(
            $r->user(),
            $this->chats->find($r->user(), $conversation),
        );
        return redirect()
            ->route("employer.conversations.index")
            ->with("status", "Đã ẩn hội thoại.");
    }
    /** CV attachments a candidate shared in chat. */
    public function resume(
        Request $r,
        Resume $resume,
        ResumeAccess $access,
    ) {
        abort_unless($access->canDownload($r->user(), $resume), 403);
        return Storage::disk("local")->download(
            $resume->path,
            $resume->filename,
        );
    }
}
