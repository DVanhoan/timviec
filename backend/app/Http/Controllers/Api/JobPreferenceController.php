<?php
namespace App\Http\Controllers\Api;
use App\Http\Requests\JobRequest;
use App\Services\PreferenceService;
use Illuminate\Http\Request;
/** The candidate's job preferences (docs/ba/08-recruitment.md, RS-07). */
class JobPreferenceController
{
    public function show(Request $r)
    {
        return PreferenceService::of($r->user());
    }
    public function update(Request $r)
    {
        $v = $r->validate([
            "roles" => "present|array|max:5",
            "roles.*" => "string|min:2|max:80",
            "locations" => "present|array|max:5",
            "locations.*" => "string|min:2|max:80",
            "employment_types" => "present|array",
            "employment_types.*" => "in:" . implode(",", array_keys(JobRequest::EMPLOYMENT_TYPES)),
            "workplaces" => "present|array",
            "workplaces.*" => "in:" . implode(",", array_keys(JobRequest::WORKPLACES)),
            "salary_min" => "nullable|integer|between:1,1000",
            "alert" => "required|boolean",
        ]);
        $r->user()->update(["job_preferences" => $v]);
        return PreferenceService::of($r->user());
    }
}
