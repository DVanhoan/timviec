<?php
namespace App\Models;
use Illuminate\Database\Eloquent\Model;
class InterviewTurn extends Model
{
    public $timestamps = false;
    protected $guarded = ["id"];
    protected function casts(): array
    {
        return ["answered_at" => "datetime"];
    }
}
