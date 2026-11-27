<?php
namespace App\Models;
use Illuminate\Database\Eloquent\Model;
class JobPost extends Model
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
            "deadline" => "date",
        ];
    }
    public function company()
    {
        return $this->belongsTo(Company::class);
    }
    public function applications()
    {
        return $this->hasMany(Application::class);
    }
    /** Today's date in Vietnam: deadlines are calendar days there. */
    public static function today(): string
    {
        return now(config("app.display_timezone"))->toDateString();
    }
    /** RB-13: open = switched on and the deadline (if any) has not passed. */
    public function scopeOpen($query)
    {
        return $query->where("is_active", true)
            ->where(fn($q) => $q->whereNull("deadline")->orWhereDate("deadline", ">=", self::today()));
    }
    public function isOpen(): bool
    {
        return $this->is_active && ($this->deadline === null || $this->deadline->toDateString() >= self::today());
    }
    public function isExpired(): bool
    {
        return $this->deadline !== null && $this->deadline->toDateString() < self::today();
    }
    /**
     * Case- and accent-insensitive LIKE over any of $columns (RB-01). The unicode_ci
     * collation already ignores most Vietnamese accents, but "đ" is its own letter,
     * so both sides map it to "d": "da nang" finds "Đà Nẵng".
     */
    public function scopeSearch($query, array $columns, string $term)
    {
        $needle = "%" . addcslashes(str_replace(["đ", "Đ"], "d", $term), "%_\\") . "%";
        return $query->where(function ($q) use ($columns, $needle) {
            foreach ($columns as $column) {
                $q->orWhereRaw("REPLACE(REPLACE($column, 'đ', 'd'), 'Đ', 'd') LIKE ?", [$needle]);
            }
        });
    }
}
