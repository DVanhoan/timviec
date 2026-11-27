<?php
namespace App\Http\Controllers\Web\Admin;
use App\Services\PostService;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\DB;
class PostController
{
    public function __construct(private PostService $posts) {}
    public function index(Request $r)
    {
        return view("admin.posts", [
            "posts" => $this->posts
                ->query($r->user()->id)
                ->orderByDesc("posts.id")
                ->paginate(20),
            "comments" => DB::table("post_comments")
                ->join("users", "post_comments.user_id", "=", "users.id")
                ->join("posts", "post_comments.post_id", "=", "posts.id")
                ->select(
                    "post_comments.*",
                    "users.name as author_name",
                    "posts.title as post_title",
                )
                ->orderByDesc("post_comments.id")
                ->limit(30)
                ->get(),
        ]);
    }
    public function destroy(int $post)
    {
        $p = DB::table("posts")->find($post);
        abort_unless($p, 404);
        $this->posts->delete($p);
        return back()->with("status", "Đã xoá bài viết.");
    }
    public function destroyComment(int $comment)
    {
        abort_unless(DB::table("post_comments")->delete($comment), 404);
        return back()->with("status", "Đã xoá bình luận.");
    }
}
