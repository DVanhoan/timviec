<?php
namespace App\Jobs;
use App\Models\User;
use App\Services\TalentService;
use Illuminate\Bus\Queueable;
use Illuminate\Contracts\Queue\ShouldQueue;
use Illuminate\Foundation\Bus\Dispatchable;
use Illuminate\Queue\InteractsWithQueue;
use Illuminate\Queue\SerializesModels;
/** Tells employers about a candidate who just became findable and fits their jobs (RS-15). */
class NotifyEmployersOfTalent implements ShouldQueue
{
    use Dispatchable, InteractsWithQueue, Queueable, SerializesModels;
    public int $tries = 3;
    public function __construct(public int $userId) {}
    public function handle(TalentService $talent): void
    {
        if ($user = User::find($this->userId)) {
            $talent->alertEmployers($user);
        }
    }
}
