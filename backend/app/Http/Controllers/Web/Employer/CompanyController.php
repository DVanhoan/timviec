<?php
namespace App\Http\Controllers\Web\Employer;
use App\Http\Requests\CompanyRequest;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\{DB, Storage};
class CompanyController
{
    public const MAX_PHOTOS = 8;
    public function edit(Request $r)
    {
        $company = DashboardController::company($r);
        return view("employer.company", [
            "company" => $company,
            "photos" => DB::table("company_photos")
                ->where("company_id", $company->id)
                ->get(),
        ]);
    }
    public function update(CompanyRequest $request)
    {
        DashboardController::company($request)->update($request->validated());
        return back()->with("status", "Đã lưu hồ sơ công ty.");
    }
    public function addPhoto(Request $r)
    {
        $company = DashboardController::company($r);
        $r->validate([
            "file" => "required|image|mimes:jpg,jpeg,png,webp|max:3072",
        ]);
        if (
            DB::table("company_photos")
                ->where("company_id", $company->id)
                ->count() >= self::MAX_PHOTOS
        ) {
            return back()->withErrors([
                "file" => "Tối đa " . self::MAX_PHOTOS . " ảnh.",
            ]);
        }
        DB::table("company_photos")->insert([
            "company_id" => $company->id,
            "path" => $r->file("file")->store("company-photos"),
            "created_at" => now(),
            "updated_at" => now(),
        ]);
        return back()->with("status", "Đã thêm ảnh.");
    }
    public function deletePhoto(Request $r, int $photo)
    {
        $p = DB::table("company_photos")
            ->where("id", $photo)
            ->where("company_id", DashboardController::company($r)->id)
            ->first();
        abort_unless($p, 404);
        DB::table("company_photos")->delete($photo);
        Storage::delete($p->path);
        return back()->with("status", "Đã xoá ảnh.");
    }
}
