<?php
namespace App\Http\Requests;
use Illuminate\Foundation\Http\FormRequest;
class JobRequest extends FormRequest
{
    public const EMPLOYMENT_TYPES = [
        "full_time" => "Toàn thời gian",
        "part_time" => "Bán thời gian",
        "contract" => "Hợp đồng",
        "internship" => "Thực tập",
        "temporary" => "Tạm thời",
        "volunteer" => "Tình nguyện",
        "apprenticeship" => "Học việc",
    ];
    public const WORKPLACES = [
        "on_site" => "Tại văn phòng",
        "hybrid" => "Kết hợp",
        "remote" => "Từ xa",
    ];
    public function authorize(): bool
    {
        return true;
    }
    protected function prepareForValidation(): void
    {
        // The web form sends skills as one comma-separated field.
        if (is_string($this->input("skills"))) {
            $this->merge([
                "skills" => array_values(
                    array_unique(
                        array_filter(
                            array_map("trim", explode(",", $this->input("skills"))),
                        ),
                    ),
                ),
            ]);
        }
        $this->merge(["is_active" => $this->boolean("is_active")]);
        foreach (["salary_min", "salary_max", "deadline"] as $key) {
            if ($this->input($key) === "") {
                $this->merge([$key => null]);
            }
        }
    }
    public function messages(): array
    {
        return ["deadline.after_or_equal" => "Hạn nộp hồ sơ không được sớm hơn hôm nay."];
    }
    public function rules(): array
    {
        return [
            "title" => "required|string|max:180",
            "description" => "required|string|max:10000",
            "skills" => "required|array|min:1|max:40",
            "skills.*" => "required|string|max:80",
            "location" => "required|string|max:150",
            "employment_type" =>
                "required|in:" . implode(",", array_keys(self::EMPLOYMENT_TYPES)),
            "salary_min" => "nullable|integer|min:0|max:4294967295",
            "salary_max" => "nullable|integer|min:0|max:4294967295|gte:salary_min",
            "experience_years" => "required|numeric|min:0|max:60",
            "is_active" => "boolean",
            "workplace" => "required|in:" . implode(",", array_keys(self::WORKPLACES)),
            "category" => "required|string|max:80",
            "level" => "required|string|max:80",
            "requirements" => "nullable|string|max:10000",
            "benefits" => "nullable|string|max:5000",
            "currency" => "required|in:VND,USD",
            // RS-10b: a calendar day in Vietnam, not earlier than today.
            "deadline" => "nullable|date_format:Y-m-d|after_or_equal:" . \App\Models\JobPost::today(),
        ];
    }
}
