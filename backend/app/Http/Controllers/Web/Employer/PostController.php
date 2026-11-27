<?php
namespace App\Http\Controllers\Web\Employer;
use App\Services\PostService;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\DB;
class PostController
{
    public function __construct(private PostService $posts) {}
    private function own(Request $r, int $post): object
    {
        $p = DB::table("posts")->find($post);
        abort_unless($p, 404);
        abort_unless($p->user_id === $r->user()->id, 403);
        return $p;
    }
    public function index(Request $r)
    {
        return view("employer.posts.index", [
            "posts" => $this->posts
                ->query($r->user()->id)
                ->where("posts.user_id", $r->user()->id)
                ->orderByDesc("posts.id")
                ->paginate(20),
            "jobs" => DashboardController::company($r)
                ->jobs()
                ->where("is_active", true)
                ->orderByDesc("id")
                ->get(["id", "title"]),
        ]);
    }
    public function store(Request $r)
    {
        $v = $r->validate([
            "title" => "required|string|max:200",
            "body" => "required|string|max:10000",
            "job_post_id" => "nullable|integer|exists:job_posts,id",
            "file" => "nullable|image|mimes:jpg,jpeg,png,webp|max:5120",
        ]);
        if (!empty($v["job_post_id"])) {
            // Only link the employer's own jobs.
            abort_unless(
                DashboardController::company($r)
                    ->jobs()
                    ->whereKey($v["job_post_id"])
                    ->exists(),
                403,
            );
        }
        $id = $this->posts->create(
            $r->user(),
            collect($v)->only("title", "body", "job_post_id")->all(),
        );
        if ($r->hasFile("file")) {
            $this->posts->attachImage(DB::table("posts")->find($id), $r->file("file"));
        }
        return redirect()
            ->route("employer.posts.show", $id)
            ->with("status", "Đã đăng bài.");
    }
    public function show(Request $r, int $post)
    {
        $this->own($r, $post);
        return view("employer.posts.show", [
            "post" => $this->posts
                ->query($r->user()->id)
                ->where("posts.id", $post)
                ->firstOrFail(),
            "comments" => $this->posts->comments($post)->paginate(30),
        ]);
    }
    public function comment(Request $r, int $post)
    {
        $this->own($r, $post);
        $v = $r->validate(["body" => "required|string|max:3000"]);
        DB::table("post_comments")->insert([
            "post_id" => $post,
            "user_id" => $r->user()->id,
            "body" => $v["body"],
            "created_at" => now(),
            "updated_at" => now(),
        ]);
        return back()->with("status", "Đã trả lời.");
    }
    public function destroy(Request $r, int $post)
    {
        $this->posts->delete($this->own($r, $post));
        return redirect()
            ->route("employer.posts.index")
            ->with("status", "Đã xoá bài viết.");
    }
}
