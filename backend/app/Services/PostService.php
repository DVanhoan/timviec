<?php
namespace App\Services;
use App\Models\{JobPost, User};
use Illuminate\Http\UploadedFile;
use Illuminate\Support\Facades\{DB, Storage};
class PostService
{
    public function query(int $viewerId)
    {
        return DB::table("posts")
            ->join("users", "posts.user_id", "=", "users.id")
            ->where("users.is_active", true)
            ->select(
                "posts.*",
                "users.name as author_name",
                "users.location as author_location",
            )
            ->selectSub(
                DB::table("post_likes")
                    ->selectRaw("count(*)")
                    ->whereColumn("post_likes.post_id", "posts.id"),
                "likes_count",
            )
            ->selectSub(
                DB::table("post_comments")
                    ->selectRaw("count(*)")
                    ->whereColumn("post_comments.post_id", "posts.id"),
                "comments_count",
            )
            ->selectSub(
                DB::table("post_likes")
                    ->selectRaw("count(*)")
                    ->whereColumn("post_likes.post_id", "posts.id")
                    ->where("post_likes.user_id", $viewerId),
                "liked",
            );
    }
    /** $data: validated title, body, optional job_post_id. */
    public function create(User $user, array $data): int
    {
        if (!empty($data["job_post_id"])) {
            abort_unless(
                JobPost::findOrFail($data["job_post_id"])->is_active,
                422,
            );
        }
        return DB::table("posts")->insertGetId(
            $data + [
                "user_id" => $user->id,
                "created_at" => now(),
                "updated_at" => now(),
            ],
        );
    }
    public function attachImage(object $post, UploadedFile $file): string
    {
        $path = $file->store("posts");
        DB::table("posts")
            ->where("id", $post->id)
            ->update(["image" => $path]);
        if ($post->image) {
            Storage::delete($post->image);
        }
        return $path;
    }
    public function comments(int $post)
    {
        return DB::table("post_comments")
            ->join("users", "post_comments.user_id", "=", "users.id")
            ->where("post_id", $post)
            ->select("post_comments.*", "users.name as author_name")
            ->orderByDesc("post_comments.id");
    }
    public function delete(object $post): void
    {
        DB::table("posts")->delete($post->id);
        if ($post->image) {
            Storage::delete($post->image);
        }
    }
}
