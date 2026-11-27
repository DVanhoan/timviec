<?php
namespace App\Models;
use Illuminate\Foundation\Auth\User as Authenticatable;
use Laravel\Sanctum\HasApiTokens;
class User extends Authenticatable
{
    use HasApiTokens;
    protected $guarded = ["id"];
    protected $hidden = ["password", "remember_token"];
    protected $attributes = ["is_active" => true, "discoverable" => false];
    protected function casts(): array
    {
        return [
            "password" => "hashed",
            "is_active" => "boolean",
            "discoverable" => "boolean",
            "skills" => "array",
            "preferences" => "array",
            "job_preferences" => "array",
        ];
    }
}
