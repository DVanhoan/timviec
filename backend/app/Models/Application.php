<?php
namespace App\Models;
use Illuminate\Database\Eloquent\Model;
class Application extends Model
{
    protected $guarded = ["id"];
    protected function casts(): array
    {
        return [
            "analysis" => "array",
            "analysis_snapshot" => "array",
            "skills" => "array",
            "is_active" => "boolean",
            "experience_years" => "float",
            "interview_at" => "datetime",
            "interview_responded_at" => "datetime",
        ];
    }
    public function job()
    {
        return $this->belongsTo(JobPost::class, "job_post_id");
    }
    public function user()
    {
        return $this->belongsTo(User::class);
    }
    public function resume()
    {
        return $this->belongsTo(Resume::class);
    }
    /** Practice interview the candidate chose to attach (RS-08). */
    public function interviewSession()
    {
        return $this->belongsTo(InterviewSession::class);
    }
}
