<?php
namespace App\Console;
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Str;
/**
 * The old project's seeder gave every post the same "Senior Node.js" description and
 * random, contradictory fields (internship + 5 years + lower-secondary school, USD
 * salaries). This rewrites those posts into coherent Vietnamese job ads so search,
 * matching and the demo make sense (docs/ba/08-recruitment.md, mục 5).
 * Only posts still carrying the seeder's description are touched, so it is idempotent.
 */
class LegacyJobPolish
{
    public const MARKER = "Senior Node.js Developer tài năng";
    /** title keyword => [summary, tasks] ; {title} and {company} are filled in. */
    private const ROLES = [
        "devsecops" => [
            "{company} tìm {title} để đưa bảo mật vào toàn bộ quy trình phát triển và triển khai phần mềm.",
            ["Xây dựng và vận hành pipeline CI/CD có kiểm tra bảo mật tự động", "Quét lỗ hổng mã nguồn, thư viện và container", "Thiết lập chính sách truy cập và quản lý bí mật", "Phối hợp với đội phát triển xử lý lỗ hổng"],
        ],
        "devops" => [
            "{company} tìm {title} để tự động hoá việc build, kiểm thử và triển khai các dịch vụ.",
            ["Xây dựng và duy trì pipeline CI/CD", "Đóng gói ứng dụng bằng Docker và vận hành trên Kubernetes", "Giám sát hệ thống, cảnh báo và xử lý sự cố", "Tối ưu chi phí và hiệu năng hạ tầng"],
        ],
        "đám mây" => [
            "{company} tìm {title} để thiết kế và vận hành hạ tầng trên nền tảng đám mây.",
            ["Thiết kế kiến trúc hạ tầng trên AWS hoặc Azure", "Tự động hoá hạ tầng bằng mã (Infrastructure as Code)", "Đảm bảo sao lưu, khả năng mở rộng và an toàn dữ liệu", "Theo dõi và tối ưu chi phí đám mây"],
        ],
        "an ninh mạng" => [
            "{company} tìm {title} để bảo vệ hệ thống và dữ liệu của công ty.",
            ["Giám sát sự kiện an ninh và phản ứng sự cố", "Đánh giá lỗ hổng, kiểm thử xâm nhập định kỳ", "Xây dựng chính sách và đào tạo nhận thức an ninh", "Theo dõi cấu hình mạng, tường lửa và quyền truy cập"],
        ],
        "kiểm thử" => [
            "{company} tìm {title} để đảm bảo chất lượng sản phẩm trước mỗi lần phát hành.",
            ["Phân tích yêu cầu và viết kịch bản kiểm thử", "Kiểm thử thủ công và tự động (Selenium)", "Ghi nhận, theo dõi lỗi trên Jira", "Tham gia kiểm thử hồi quy trước khi phát hành"],
        ],
        "phân tích dữ liệu" => [
            "{company} tìm {title} để biến dữ liệu kinh doanh thành báo cáo và quyết định.",
            ["Truy vấn và làm sạch dữ liệu bằng SQL, Python", "Xây dựng dashboard trên Power BI", "Phân tích xu hướng và đề xuất cải tiến", "Làm việc với các phòng ban để xác định chỉ số cần theo dõi"],
        ],
        "phân tích nghiệp vụ" => [
            "{company} tìm {title} làm cầu nối giữa khách hàng và đội phát triển.",
            ["Thu thập và phân tích yêu cầu nghiệp vụ", "Viết tài liệu đặc tả, user story và tiêu chí chấp nhận", "Vẽ luồng nghiệp vụ, phối hợp kiểm thử chấp nhận", "Theo dõi thay đổi yêu cầu trong suốt dự án"],
        ],
        "ui/ux" => [
            "{company} tìm {title} để thiết kế trải nghiệm sản phẩm số dễ dùng.",
            ["Nghiên cứu người dùng và xây dựng luồng trải nghiệm", "Thiết kế wireframe, prototype trên Figma", "Xây dựng và duy trì design system", "Phối hợp với lập trình viên để triển khai đúng thiết kế"],
        ],
        "thiết kế" => [
            "{company} tìm {title} để sản xuất ấn phẩm truyền thông và nhận diện thương hiệu.",
            ["Thiết kế ấn phẩm số và in ấn bằng Photoshop, Illustrator", "Phát triển ý tưởng hình ảnh cho chiến dịch", "Đảm bảo nhất quán bộ nhận diện thương hiệu", "Phối hợp với đội marketing theo kế hoạch nội dung"],
        ],
        "marketing" => [
            "{company} tìm {title} để lên kế hoạch và triển khai các chiến dịch tiếp thị.",
            ["Lập kế hoạch và triển khai chiến dịch trên Facebook Ads, Google", "Tối ưu SEO và nội dung website", "Đo lường hiệu quả chiến dịch, báo cáo định kỳ", "Phối hợp với đội thiết kế và kinh doanh"],
        ],
        "quản lý" => [
            "{company} tìm {title} để điều phối đội ngũ và đảm bảo dự án đúng tiến độ.",
            ["Lập kế hoạch, phân công và theo dõi tiến độ", "Quản lý rủi ro, phạm vi và nguồn lực", "Tổ chức các buổi họp Scrum, báo cáo cho ban lãnh đạo", "Hỗ trợ và phát triển các thành viên trong nhóm"],
        ],
        "frontend" => [
            "{company} tìm {title} để xây dựng giao diện web nhanh, đẹp và dễ dùng.",
            ["Phát triển giao diện bằng React, HTML, CSS", "Kết nối API và quản lý trạng thái ứng dụng", "Tối ưu hiệu năng và khả năng truy cập", "Viết test và review code"],
        ],
        "backend" => [
            "{company} tìm {title} để xây dựng API và dịch vụ phía máy chủ.",
            ["Thiết kế và phát triển REST API", "Thiết kế cơ sở dữ liệu và tối ưu truy vấn", "Viết test tự động và review code", "Theo dõi, xử lý sự cố trên môi trường production"],
        ],
        "full stack" => [
            "{company} tìm {title} để phát triển tính năng trọn vẹn từ giao diện đến máy chủ.",
            ["Phát triển giao diện bằng React", "Xây dựng API bằng Node.js và cơ sở dữ liệu SQL", "Triển khai và theo dõi ứng dụng", "Tham gia phân tích yêu cầu cùng đội sản phẩm"],
        ],
        "di động" => [
            "{company} tìm {title} để phát triển ứng dụng di động cho hàng nghìn người dùng.",
            ["Phát triển ứng dụng Android bằng Kotlin", "Tích hợp API, xử lý dữ liệu ngoại tuyến", "Tối ưu hiệu năng và mức dùng pin", "Phát hành ứng dụng lên kho ứng dụng"],
        ],
        "laravel" => [
            "{company} tìm {title} để phát triển các hệ thống web nội bộ và cho khách hàng.",
            ["Phát triển tính năng bằng PHP, Laravel", "Thiết kế cơ sở dữ liệu MySQL", "Viết API cho ứng dụng di động", "Viết test và tham gia review code"],
        ],
        "" => [
            "{company} tìm {title} tham gia phát triển sản phẩm phần mềm.",
            ["Phân tích yêu cầu và thiết kế giải pháp", "Lập trình, viết test và review code", "Phối hợp với đội kiểm thử và sản phẩm", "Liên tục cải thiện chất lượng mã nguồn"],
        ],
    ];
    /** level => [experience years, education, salary min, salary max] (VND / tháng) */
    private const LEVELS = [
        "Junior" => [1, "Tốt nghiệp Cao đẳng hoặc Đại học chuyên ngành liên quan", 9_000_000, 16_000_000],
        "Senior" => [3, "Tốt nghiệp Đại học chuyên ngành liên quan", 20_000_000, 35_000_000],
        "Leader" => [5, "Tốt nghiệp Đại học, ưu tiên có kinh nghiệm quản lý nhóm", 35_000_000, 55_000_000],
    ];
    private const BENEFITS = "Lương tháng 13 và thưởng theo hiệu quả công việc; bảo hiểm đầy đủ theo luật; khám sức khoẻ định kỳ; 12 ngày phép mỗi năm; ngân sách đào tạo và chứng chỉ.";

    public static function run(): int
    {
        $jobs = DB::table("job_posts")
            ->join("companies", "companies.id", "=", "job_posts.company_id")
            ->where("job_posts.description", "like", "%" . self::MARKER . "%")
            ->select("job_posts.*", "companies.name as company_name")
            ->get();
        foreach ($jobs as $j) {
            DB::table("job_posts")->where("id", $j->id)->update(self::rewrite($j));
        }
        return $jobs->count();
    }

    private static function rewrite(object $j): array
    {
        $title = (string) $j->title;
        $key = collect(array_keys(self::ROLES))->first(fn($k) => $k !== "" && Str::contains(Str::lower($title), $k)) ?? "";
        [$summary, $tasks] = self::ROLES[$key];
        $fill = fn(string $s) => strtr($s, ["{title}" => $title, "{company}" => $j->company_name]);
        // Deterministic per post so re-running gives the same data.
        $level = in_array($j->level, ["Junior", "Senior", "Leader"], true) ? $j->level : "Junior";
        $type = match (true) {
            $j->id % 9 === 0 && $level === "Junior" => "internship",
            $j->id % 5 === 0 => "part_time",
            $j->id % 11 === 0 => "contract",
            default => "full_time",
        };
        $workplace = $j->id % 6 === 0 ? "remote" : ($j->id % 4 === 0 ? "hybrid" : "on_site");
        [$years, $education, $min, $max] = self::LEVELS[$level];
        if ($type === "internship") {
            [$years, $min, $max] = [0, 3_000_000, 5_000_000];
        }
        $skills = json_decode((string) $j->skills, true) ?: [];
        $tech = array_values(array_filter($skills, fn($s) => $s === strip_tags($s) && preg_match('/^[\x20-\x7E]+$/', $s)));
        $soft = array_values(array_diff($skills, $tech));
        $keep = array_merge($tech, array_slice($soft, 0, 2));
        $requirements = $education . ". "
            . ($years > 0 ? "Có tối thiểu $years năm kinh nghiệm ở vị trí tương đương. " : "Chào đón sinh viên năm cuối và người mới tốt nghiệp. ")
            . ($tech ? "Thành thạo " . implode(", ", $tech) . ". " : "")
            . "Chủ động, cẩn thận và có tinh thần học hỏi.";
        return [
            "description" => $fill($summary) . "\n\nNhiệm vụ chính:\n" . collect($tasks)->map(fn($t) => "• $t")->implode("\n"),
            "requirements" => $requirements,
            "benefits" => self::BENEFITS,
            "skills" => json_encode($keep, JSON_UNESCAPED_UNICODE),
            "employment_type" => $type,
            "workplace" => $workplace,
            "experience_years" => $years,
            "salary_min" => $min,
            "salary_max" => $max,
            "currency" => "VND",
            "level" => $level,
        ];
    }
}
