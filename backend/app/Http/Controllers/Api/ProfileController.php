<?php
namespace App\Http\Controllers\Api;
use App\Models\{Application, User, ProfileEntry};
use Illuminate\Http\Request;
use Illuminate\Support\Facades\{DB, Storage};
use Illuminate\Validation\Rule;
class ProfileController
{
    public function show(Request $r)
    {
        $id = $r->user()->id;
        return [
            "user" => $r->user(),
            "entries" => ProfileEntry::where("user_id", $id)->get(),
            // Shown in the profile header of the app.
            "stats" => [
                "following_companies" => DB::table("company_follows")->where("user_id", $id)->count(),
                "applications" => Application::where("user_id", $id)->count(),
            ],
        ];
    }
    public function update(Request $r)
    {
        $v = $r->validate([
            "name" => "required|string|max:120",
            "summary" => "nullable|string|max:5000",
            "location" => "nullable|string|max:150",
            "phone" => "nullable|string|max:30",
            "date_of_birth" => "nullable|date|before:today",
            "gender" => "nullable|in:male,female,other,undisclosed",
            "skills" => "sometimes|array|max:100",
            "skills.*" => "string|max:80",
            "discoverable" => "sometimes|boolean",
        ]);
        $r->user()->update($v);
        return $r->user();
    }
    public function avatar(Request $r)
    {
        $r->validate([
            "file" => "required|image|mimes:jpg,jpeg,png,webp|max:2048",
        ]);
        $old = $r->user()->avatar;
        $path = $r->file("file")->store("avatars", "local");
        $r->user()->update(["avatar" => $path]);
        if ($old) {
            Storage::disk("local")->delete($old);
        }
        return $r->user();
    }
    public function avatarFile(User $user)
    {
        abort_unless($user->avatar, 404);
        return Storage::disk("local")->response($user->avatar);
    }
    public function store(Request $r)
    {
        $v = $this->fields($r);
        return response()->json(
            ProfileEntry::create($v + ["user_id" => $r->user()->id]),
            201,
        );
    }
    public function edit(Request $r, ProfileEntry $entry)
    {
        abort_unless($entry->user_id === $r->user()->id, 403);
        $entry->update($this->fields($r));
        return $entry;
    }
    public function remove(Request $r, ProfileEntry $entry)
    {
        abort_unless($entry->user_id === $r->user()->id, 403);
        $entry->delete();
        return response()->noContent();
    }
    private function fields(Request $r): array
    {
        $v = $r->validate([
            "kind" => "required|in:experience,education,language,award",
            "data" => "required|array",
        ]);
        $common = ["data.description" => "nullable|string|max:5000"];
        $dates = [
            "data.start_date" => "required|date",
            "data.end_date" => "nullable|date|after_or_equal:data.start_date",
            "data.current" => "sometimes|boolean",
        ];
        $rules = match ($v["kind"]) {
            "experience" => [
                "data.title" => "required|string|max:150",
                "data.company" => "required|string|max:150",
            ] +
                $dates +
                $common,
            "education" => [
                "data.level" => "required|string|max:150",
                "data.institution" => "required|string|max:150",
                "data.field" => "required|string|max:150",
            ] +
                $dates +
                $common,
            "language" => [
                "data.name" => "required|string|max:80",
                "data.first_language" => "required|boolean",
                "data.oral" => "required|integer|between:0,10",
                "data.written" => "required|integer|between:0,10",
            ],
            "award" => [
                "data.title" => "required|string|max:150",
                "data.achievement" => "required|string|max:200",
                "data.end_date" => "required|date",
            ] + $common,
        };
        $validated = $r->validate($rules);
        // Whitelist every stored key; never persist arbitrary client attributes.
        return ["kind" => $v["kind"], "data" => $validated["data"]];
    }
    public function preferences(Request $r)
    {
        $v = $r->validate([
            "notifications" => "required|boolean",
            "dark_mode" => "required|boolean",
        ]);
        $r->user()->update(["preferences" => $v]);
        return $v;
    }
}
