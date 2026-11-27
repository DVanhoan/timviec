<?php
namespace App\Http\Controllers\Api;
use App\Jobs\ParseResume;
use App\Models\{Application, Resume};
use App\Services\ResumeAccess;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\{DB, Storage};
class ResumeController
{
    private const FIELDS = [
        "id",
        "filename",
        "status",
        "analysis",
        "error",
        "created_at",
    ];
    private function own(Request $r, Resume $resume): void
    {
        abort_unless($resume->user_id === $r->user()->id, 403);
    }
    public function store(Request $r)
    {
        $v = $r->validate([
            "file" => "required|file|mimes:pdf,docx,txt|max:5120",
        ]);
        $file = $v["file"];
        $path = $file->store("resumes/" . $r->user()->id, "local");
        $cv = Resume::create([
            "user_id" => $r->user()->id,
            "filename" => $file->getClientOriginalName(),
            "path" => $path,
        ]);
        ParseResume::dispatch($cv->id);
        return response()->json($cv, 202);
    }
    public function index(Request $r)
    {
        return Resume::where("user_id", $r->user()->id)
            ->orderByDesc("id")
            ->get(self::FIELDS);
    }
    public function show(Request $r, Resume $resume)
    {
        $this->own($r, $resume);
        return $resume->only(...self::FIELDS);
    }
    public function select(Request $r, Resume $resume)
    {
        abort_unless(
            $resume->user_id === $r->user()->id && $resume->status === "ready",
            422,
        );
        $r->user()->update(["selected_resume_id" => $resume->id]);
        return $resume;
    }
    public function download(Request $r, Resume $resume, ResumeAccess $access)
    {
        abort_unless($access->canDownload($r->user(), $resume), 403);
        return Storage::disk("local")->download(
            $resume->path,
            $resume->filename,
        );
    }
    public function analysis(Request $r, Resume $resume)
    {
        $this->own($r, $resume);
        abort_unless($resume->status === "ready", 422);
        $v = $r->validate([
            "skills" => "required|array|max:100",
            "skills.*" => "string|max:80",
            "experience_years" => "nullable|numeric|between:0,60",
        ]);
        $resume->update([
            "analysis" => array_merge($resume->analysis ?? [], $v, [
                "reviewed" => true,
            ]),
        ]);
        // RS-15: corrected skills may now fit employers' jobs.
        if ($r->user()->discoverable) {
            \App\Jobs\NotifyEmployersOfTalent::dispatch($r->user()->id);
        }
        return $resume;
    }
    public function destroy(Request $r, Resume $resume)
    {
        $this->own($r, $resume);
        abort_if(
            Application::where("resume_id", $resume->id)->exists() ||
                DB::table("messages")
                    ->where("resume_id", $resume->id)
                    ->exists(),
            409,
            "CV đang gắn với đơn ứng tuyển hoặc tin nhắn.",
        );
        if ($r->user()->selected_resume_id === $resume->id) {
            $r->user()->update(["selected_resume_id" => null]);
        }
        Storage::disk("local")->delete($resume->path);
        $resume->delete();
        return response()->noContent();
    }
}
