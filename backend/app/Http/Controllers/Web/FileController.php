<?php
namespace App\Http\Controllers\Web;
use App\Models\User;
use Illuminate\Support\Facades\{DB, Storage};
/** Streams private images for signed-in portal users. */
class FileController
{
    public function companyPhoto(int $photo)
    {
        $p = DB::table("company_photos")->find($photo);
        abort_unless($p, 404);
        return Storage::response($p->path);
    }
    public function postImage(int $post)
    {
        $p = DB::table("posts")->find($post);
        abort_unless($p?->image, 404);
        return Storage::response($p->image);
    }
    public function avatar(User $user)
    {
        abort_unless($user->avatar, 404);
        return Storage::disk("local")->response($user->avatar);
    }
}
