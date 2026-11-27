<?php
namespace App\Http\Controllers\Api;
use App\Models\Company;
use App\Services\PostService;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\{DB, Storage};
class CommunityController
{
    public function __construct(private PostService $posts) {}
    public function posts(Request $r)
    {
        $v = $r->validate([
            "company_id" => "nullable|integer|exists:companies,id",
        ]);
        $query = $this->posts->query($r->user()->id);
        if (!empty($v["company_id"])) {
            $query->where(
                "posts.user_id",
                Company::findOrFail($v["company_id"])->user_id,
            );
        }
        return $query->orderByDesc("posts.id")->paginate(20);
    }
    public function post(Request $r, int $post)
    {
        return $this->posts
            ->query($r->user()->id)
            ->where("posts.id", $post)
            ->firstOrFail();
    }
    public function createPost(Request $r)
    {
        $v = $r->validate([
            "title" => "required|string|max:200",
            "body" => "required|string|max:10000",
            "job_post_id" => "nullable|integer|exists:job_posts,id",
        ]);
        $id = $this->posts->create($r->user(), $v);
        return response()->json($this->post($r, $id), 201);
    }
    public function postImage(Request $r, int $post)
    {
        $p = DB::table("posts")->find($post);
        abort_unless($p, 404);
        abort_unless($p->user_id === $r->user()->id, 403);
        $r->validate([
            "file" => "required|image|mimes:jpg,jpeg,png,webp|max:5120",
        ]);
        return ["image" => $this->posts->attachImage($p, $r->file("file"))];
    }
    public function image(int $post)
    {
        $p = DB::table("posts")->find($post);
        abort_unless($p?->image, 404);
        return Storage::response($p->image);
    }
    public function like(Request $r, int $post)
    {
        abort_unless(DB::table("posts")->where("id", $post)->exists(), 404);
        $v = $r->validate(["liked" => "required|boolean"]);
        $keys = ["post_id" => $post, "user_id" => $r->user()->id];
        if ($v["liked"]) {
            DB::table("post_likes")->insertOrIgnore($keys);
        } else {
            DB::table("post_likes")->where($keys)->delete();
        }
        return ["liked" => $v["liked"]];
    }
    public function comments(int $post)
    {
        abort_unless(DB::table("posts")->where("id", $post)->exists(), 404);
        return $this->posts->comments($post)->paginate(30);
    }
    public function comment(Request $r, int $post)
    {
        abort_unless(DB::table("posts")->where("id", $post)->exists(), 404);
        $v = $r->validate(["body" => "required|string|max:3000"]);
        $id = DB::table("post_comments")->insertGetId(
            $v + [
                "post_id" => $post,
                "user_id" => $r->user()->id,
                "created_at" => now(),
                "updated_at" => now(),
            ],
        );
        return response()->json(["id" => $id] + $v, 201);
    }
    public function companies(Request $r)
    {
        $v = $r->validate([
            "q" => "nullable|string|max:100",
            "following" => "nullable|boolean",
        ]);
        $query = Company::query()
            ->withCount("followers")
            ->when(
                $v["q"] ?? null,
                fn($q, $s) => $q->whereLike("name", "%" . $s . "%"),
            );
        if ($r->boolean("following")) {
            $query->whereIn(
                "id",
                DB::table("company_follows")
                    ->where("user_id", $r->user()->id)
                    ->select("company_id"),
            );
        }
        $result = $query->paginate(20);
        $ids = DB::table("company_follows")
            ->where("user_id", $r->user()->id)
            ->pluck("company_id");
        $result
            ->getCollection()
            ->each(
                fn($c) => $c->setAttribute("following", $ids->contains($c->id)),
            );
        return $result;
    }
    public function company(Request $r, Company $company)
    {
        $company->loadCount("followers");
        $company->setAttribute(
            "following",
            DB::table("company_follows")
                ->where([
                    "user_id" => $r->user()->id,
                    "company_id" => $company->id,
                ])
                ->exists(),
        );
        return $company;
    }
    public function follow(Request $r, Company $company)
    {
        $v = $r->validate(["following" => "required|boolean"]);
        $keys = ["user_id" => $r->user()->id, "company_id" => $company->id];
        if ($v["following"]) {
            DB::table("company_follows")->insertOrIgnore($keys);
        } else {
            DB::table("company_follows")->where($keys)->delete();
        }
        return $v;
    }
    public function photos(Company $company)
    {
        return DB::table("company_photos")
            ->where("company_id", $company->id)
            ->select("id", "company_id", "created_at")
            ->get();
    }
    public function photo(int $photo)
    {
        $p = DB::table("company_photos")->find($photo);
        abort_unless($p, 404);
        return Storage::response($p->path);
    }
}
