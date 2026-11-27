<?php
namespace App\Models;
use Illuminate\Database\Eloquent\Model;
class InterviewSession extends Model
{
    protected $guarded = ["id"];
    protected function casts(): array
    {
        return [
            "evaluation" => "array",
            "plan" => "array",
            "context" => "array",
            "finished_at" => "datetime",
        ];
    }
    public function turns()
    {
        return $this->hasMany(InterviewTurn::class)->orderBy("position");
    }
    public function job()
    {
        return $this->belongsTo(JobPost::class, "job_post_id");
    }
    public static function label(?int $score): ?string
    {
        if ($score === null) {
            return null;
        }
        return match (true) {
            $score < 40 => "Cần luyện thêm nhiều",
            $score < 60 => "Đang tiến bộ",
            $score < 80 => "Khá tốt",
            default => "Rất tốt",
        };
    }
}
