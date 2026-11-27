<?php
namespace App\Jobs;
use App\Models\JobPost;
use App\Services\PreferenceService;
use Illuminate\Bus\Queueable;
use Illuminate\Contracts\Queue\ShouldQueue;
use Illuminate\Foundation\Bus\Dispatchable;
use Illuminate\Queue\InteractsWithQueue;
use Illuminate\Queue\SerializesModels;
/** Alerts candidates about a new or reopened job that fits them (RS-07.3). Runs off the request: it calls the AI service. */
class SendJobAlerts implements ShouldQueue
{
    use Dispatchable, InteractsWithQueue, Queueable, SerializesModels;
    public int $tries = 3;
    public function __construct(public int $jobPostId) {}
    public function handle(PreferenceService $prefs): void
    {
        $job = JobPost::with("company")->find($this->jobPostId);
        if ($job) {
            $prefs->alertFor($job);
        }
    }
}
