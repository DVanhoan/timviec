<?php
namespace App\Models;
use Illuminate\Database\Eloquent\Model;
class Company extends Model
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
        ];
    }
    public function jobs()
    {
        return $this->hasMany(JobPost::class);
    }
    public function followers()
    {
        return $this->belongsToMany(User::class, "company_follows");
    }
}
