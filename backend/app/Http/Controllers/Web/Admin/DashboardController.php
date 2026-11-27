<?php
namespace App\Http\Controllers\Web\Admin;
use App\Models\{Application, JobPost, User};
use Illuminate\Support\Facades\DB;
class DashboardController
{
    public function __invoke()
    {
        return view("admin.dashboard", [
            "users" => User::selectRaw("role, count(*) as total")
                ->groupBy("role")
                ->pluck("total", "role"),
            "locked" => User::where("is_active", false)->count(),
            "openJobs" => JobPost::where("is_active", true)->count(),
            "closedJobs" => JobPost::where("is_active", false)->count(),
            "applications" => Application::selectRaw("status, count(*) as total")
                ->groupBy("status")
                ->pluck("total", "status"),
            "posts" => DB::table("posts")->count(),
            "newUsers" => User::latest("id")->limit(8)->get(),
        ]);
    }
}
