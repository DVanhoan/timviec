<?php
namespace App\Http\Controllers\Api;
use App\Models\JobPost;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\DB;
class SavedJobController
{
    public function index(Request $r)
    {
        return JobPost::whereIn(
            "id",
            DB::table("saved_jobs")
                ->where("user_id", $r->user()->id)
                ->select("job_post_id"),
        )
            ->with("company:id,name")
            ->get();
    }
    public function store(Request $r, JobPost $job)
    {
        abort_unless($job->isOpen(), 404);
        DB::table("saved_jobs")->insertOrIgnore([
            "user_id" => $r->user()->id,
            "job_post_id" => $job->id,
        ]);
        return ["saved" => true];
    }
    public function destroy(Request $r, JobPost $job)
    {
        DB::table("saved_jobs")
            ->where("user_id", $r->user()->id)
            ->where("job_post_id", $job->id)
            ->delete();
        return ["saved" => false];
    }
    public function clear(Request $r)
    {
        DB::table("saved_jobs")->where("user_id", $r->user()->id)->delete();
        return response()->noContent();
    }
}
