<?php
namespace App\Console;
use App\Models\{User, Company, JobPost, ProfileEntry};
use Illuminate\Support\Facades\DB;
class DemoData
{
    public static function seed(): void
    {
        User::firstOrCreate(
            ["email" => "admin@jobspot.test"],
            [
                "name" => "Quản trị CareerUp",
                "password" => "Demo12345!",
                "role" => "admin",
            ],
        );
        $candidate = User::firstOrCreate(
            ["email" => "candidate@jobspot.test"],
            [
                "name" => "Nguyễn Minh Anh",
                "password" => "Demo12345!",
                "role" => "candidate",
                "location" => "Đà Nẵng",
                "summary" =>
                    "Lập trình viên Android quan tâm đến sản phẩm hữu ích.",
                "skills" => ["Kotlin", "Git", "Android"],
                "preferences" => [
                    "notifications" => true,
                    "dark_mode" => false,
                ],
            ],
        );
        if ($candidate->wasRecentlyCreated) {
            ProfileEntry::create([
                "user_id" => $candidate->id,
                "kind" => "education",
                "data" => [
                    "level" => "Cử nhân Công nghệ thông tin",
                    "institution" => "Trường ĐH CNTT & TT Việt - Hàn (VKU)",
                    "field" => "Công nghệ thông tin",
                    "start_date" => "2022-09-01",
                    "end_date" => "2026-06-01",
                    "current" => false,
                ],
            ]);
        }
        foreach (
            [
                [
                    "employer@jobspot.test",
                    "CareerUp Labs",
                    "Technology",
                    ["Kotlin", "Android", "Git"],
                ],
                [
                    "design@jobspot.test",
                    "Pixel Studio",
                    "Design",
                    ["Figma", "Thiết kế UI/UX", "Giao tiếp"],
                ],
                [
                    "backend@jobspot.test",
                    "Cloudworks",
                    "Technology",
                    ["PHP", "Laravel", "SQL"],
                ],
            ]
            as $i => [$email, $name, $category, $skills]
        ) {
            $owner = User::firstOrCreate(
                ["email" => $email],
                [
                    "name" => "Nhà tuyển dụng " . $name,
                    "password" => "Demo12345!",
                    "role" => "employer",
                    "location" => "Đà Nẵng",
                ],
            );
            $company = Company::firstOrCreate(
                ["user_id" => $owner->id],
                [
                    "name" => $name,
                    "description" =>
                        "Công ty minh họa cho bản demo CareerUp. Chúng tôi xây dựng sản phẩm số và chú trọng phát triển đội ngũ.",
                    "location" => "Đà Nẵng",
                    "industry" => ["Technology" => "Công nghệ", "Design" => "Thiết kế"][$category] ?? $category,
                    "employee_size" => "50–100 nhân viên",
                    "company_type" => "Công ty tư nhân",
                    "founded_year" => 2020,
                    "specialization" => implode(", ", $skills),
                ],
            );
            foreach (["Junior", "Senior"] as $j => $level) {
                JobPost::firstOrCreate(
                    [
                        "company_id" => $company->id,
                        "title" =>
                            [
                                "Lập trình viên Android",
                                "Nhà thiết kế UI/UX",
                                "Lập trình viên Laravel",
                            ][$i] .
                            ($level === "Senior" ? " (cấp cao)" : ""),
                    ],
                    [
                        "description" =>
                            "Tham gia phát triển sản phẩm cùng nhóm thiết kế và kỹ thuật. Phân tích yêu cầu, triển khai tính năng và kiểm tra chất lượng.",
                        "requirements" =>
                            "Có kiến thức " .
                            implode(", ", $skills) .
                            ". Biết làm việc nhóm và chủ động học hỏi.",
                        "benefits" =>
                            "Lịch làm việc linh hoạt; đào tạo chuyên môn; hỗ trợ thiết bị.",
                        "skills" => $skills,
                        "location" => "Đà Nẵng",
                        "employment_type" => $j ? "full_time" : "part_time",
                        "workplace" => $i ? "hybrid" : "remote",
                        "experience_years" => $j ? 3 : 0,
                        "salary_min" => $j ? 25000000 : 10000000,
                        "salary_max" => $j ? 40000000 : 18000000,
                        "currency" => "VND",
                        "level" => $level,
                        "category" => $category,
                    ],
                );
            }
            if (!DB::table("posts")->where("user_id", $owner->id)->exists()) {
                DB::table("posts")->insert([
                    "user_id" => $owner->id,
                    "title" => "Gia nhập " . $name,
                    "body" =>
                        "Chúng tôi đang tìm đồng đội mới. Xem các tin tuyển dụng và gửi CV qua CareerUp.",
                    "created_at" => now(),
                    "updated_at" => now(),
                ]);
            }
        }
    }
}
