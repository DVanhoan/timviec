<?php
namespace App\Http\Controllers\Web\Employer;
use App\Models\{JobPost, ProfileEntry, User};
use App\Services\{ApplicationService, ConversationService, TalentService};
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Gate;
/** Talent search for one job (docs/ba/08-recruitment.md, RS-13). */
class TalentController
{
    public function index(Request $r, JobPost $job, TalentService $talent)
    {
        Gate::authorize("manage", $job);
        $v = $r->validate([
            "location" => "nullable|string|max:120",
            "min_score" => "nullable|numeric|between:0,100",
        ]);
        return view("employer.talent.index", [
            "job" => $job,
            "rows" => $job->isOpen()
                ? $talent->rank($job, $v["location"] ?? null, isset($v["min_score"]) ? (float) $v["min_score"] : null)
                : collect(),
        ]);
    }
    public function show(JobPost $job, User $user, TalentService $talent, ApplicationService $apps)
    {
        Gate::authorize("manage", $job);
        abort_unless(TalentService::visible()->whereKey($user->id)->exists(), 404);
        $row = $talent->rank($job)->firstWhere("user.id", $user->id);
        abort_unless($row, 404);
        return view("employer.talent.show", [
            "job" => $job,
            "row" => $row,
            // RB-10: profile only; no email or phone here.
            "entries" => ProfileEntry::where("user_id", $user->id)->get(),
        ]);
    }
    public function invite(Request $r, JobPost $job, User $user, TalentService $talent, ConversationService $chats)
    {
        Gate::authorize("manage", $job);
        $v = $r->validate(["message" => "nullable|string|max:2000"]);
        $talent->invite($r->user(), $job->load("company"), $user, $v["message"] ?? null, $chats);
        return back()->with("status", "Đã gửi lời mời ứng tuyển tới " . $user->name . ".");
    }
}
