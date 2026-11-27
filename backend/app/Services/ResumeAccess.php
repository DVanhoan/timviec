<?php
namespace App\Services;
use App\Models\{Application, Resume, User};
use Illuminate\Support\Facades\DB;
class ResumeAccess
{
    /** Owner, an employer the CV was submitted to, or a chat participant it was shared with. */
    public function canDownload(User $user, Resume $resume): bool
    {
        if ($resume->user_id === $user->id) {
            return true;
        }
        if (
            $user->role === "employer" &&
            Application::where("resume_id", $resume->id)
                ->whereHas(
                    "job",
                    fn($q) => $q->whereHas(
                        "company",
                        fn($c) => $c->where("user_id", $user->id),
                    ),
                )
                ->exists()
        ) {
            return true;
        }
        return DB::table("messages")
            ->join(
                "conversations",
                "messages.conversation_id",
                "=",
                "conversations.id",
            )
            ->where("messages.resume_id", $resume->id)
            ->where(
                fn($q) => $q
                    ->where("conversations.candidate_id", $user->id)
                    ->orWhere("conversations.employer_id", $user->id),
            )
            ->exists();
    }
}
