<?php
namespace App\Models;
use Illuminate\Database\Eloquent\Model;
class JobInvitation extends Model
{
    protected $guarded = ["id"];
    public function job()
    {
        return $this->belongsTo(JobPost::class, "job_post_id");
    }
    public function user()
    {
        return $this->belongsTo(User::class);
    }
}
