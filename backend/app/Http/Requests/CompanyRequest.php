<?php
namespace App\Http\Requests;
use Illuminate\Foundation\Http\FormRequest;
class CompanyRequest extends FormRequest
{
    public function authorize(): bool
    {
        return true;
    }
    public function rules(): array
    {
        return [
            "name" => "required|string|max:150",
            "description" => "nullable|string|max:5000",
            "website" => "nullable|url|max:255",
            "location" => "nullable|string|max:120",
            "industry" => "nullable|string|max:120",
            "employee_size" => "nullable|string|max:80",
            "company_type" => "nullable|string|max:80",
            "founded_year" => "nullable|integer|between:1800,2100",
            "specialization" => "nullable|string|max:200",
        ];
    }
}
