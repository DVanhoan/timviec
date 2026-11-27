<?php
namespace App\Jobs;
use App\Models\Resume;
use App\Services\AiClient;
use Illuminate\Bus\Queueable;
use Illuminate\Contracts\Queue\ShouldQueue;
use Illuminate\Foundation\Bus\Dispatchable;
use Illuminate\Queue\InteractsWithQueue;
use Illuminate\Queue\SerializesModels;
use Illuminate\Support\Facades\Storage;
class ParseResume implements ShouldQueue
{
    use Dispatchable, InteractsWithQueue, Queueable, SerializesModels;
    public int $tries = 3;
    public function __construct(public int $resumeId) {}
    public function handle(AiClient $ai): void
    {
        $resume = Resume::find($this->resumeId);
        if (!$resume) {
            return;
        }
        $resume->update(["status" => "processing", "error" => null]);
        $result = $ai->parse(
            Storage::disk("local")->path($resume->path),
            $resume->filename,
        );
        $resume->update([
            "status" => "ready",
            "text" => $result["text"],
            "analysis" => $result["analysis"],
        ]);
        // RS-15: a findable candidate with a fresh CV may fit employers' jobs.
        if (\App\Models\User::whereKey($resume->user_id)->value("discoverable")) {
            NotifyEmployersOfTalent::dispatch($resume->user_id);
        }
    }
    public function failed(?\Throwable $e): void
    {
        Resume::find($this->resumeId)?->update([
            "status" => "failed",
            "error" => "Không thể phân tích CV. Hãy tải lại tệp hợp lệ.",
        ]);
    }
}
