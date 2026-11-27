<?php
namespace App\Http\Controllers\Web\Employer;
use App\Models\{Application, Company, JobPost};
use Illuminate\Http\Request;
use Illuminate\Support\Facades\DB;
class DashboardController
{
    public static function company(Request $r): Company
    {
        return Company::firstOrCreate(
            ["user_id" => $r->user()->id],
            ["name" => $r->user()->name],
        );
    }
    public function __invoke(Request $r)
    {
        $company = self::company($r);
        $applications = Application::whereHas(
            "job",
            fn($q) => $q->where("company_id", $company->id),
        );
        return view("employer.dashboard", [
            "company" => $company,
            "openJobs" => JobPost::where("company_id", $company->id)
                ->where("is_active", true)
                ->count(),
            "newApplications" => (clone $applications)
                ->where("status", "submitted")
                ->count(),
            "totalApplications" => (clone $applications)->count(),
            "unreadMessages" => DB::table("messages")
                ->join(
                    "conversations",
                    "messages.conversation_id",
                    "=",
                    "conversations.id",
                )
                ->where("conversations.employer_id", $r->user()->id)
                ->where("messages.user_id", "!=", $r->user()->id)
                ->whereNull("messages.read_at")
                ->count(),
            "recent" => (clone $applications)
                ->with("user:id,name", "job:id,title")
                ->latest()
                ->limit(8)
                ->get(),
        ]);
    }
}
