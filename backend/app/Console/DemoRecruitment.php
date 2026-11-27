<?php
namespace App\Console;
use App\Jobs\ParseResume;
use App\Models\{Application, JobPost, Resume, User};
use App\Services\ApplicationService;
use Illuminate\Support\Facades\Storage;
/**
 * Demo candidates with real CVs and applications in every status, so the
 * recruitment loop (CV -> AI match -> apply -> employer ranking -> status) can be
 * shown end to end (docs/ba/08-recruitment.md, mục 5). Goes through the same
 * code paths as the app: CVs are parsed by the AI service, applications are
 * scored by it. Idempotent: existing accounts, CVs and applications are kept.
 */
class DemoRecruitment
{
    /** email => [name, location, title keywords to apply for, CV text] */
    private const CANDIDATES = [
        "ungvien.android@jobspot.test" => ["Trần Quốc Bảo", "Đà Nẵng", ["Android", "di động"],
            "Lập trình viên Android, 3 năm kinh nghiệm.\nKỸ NĂNG\nKotlin, Java, Android, Jetpack Compose, Git, REST API, SQL, Firebase\nKINH NGHIỆM\nLập trình viên Android — Công ty Phần mềm Biển Xanh (2022 – nay)\n- Xây dựng ứng dụng đặt lịch bằng Kotlin và Jetpack Compose, 50.000 người dùng.\n- Giảm 30% lỗi crash nhờ viết test và theo dõi Firebase Crashlytics.\nHỌC VẤN\nĐại học Bách khoa Đà Nẵng, Công nghệ thông tin (2018 – 2022)"],
        "ungvien.laravel@jobspot.test" => ["Lê Thị Hồng Nhung", "Hà Nội", ["Laravel", "Backend"],
            "Lập trình viên PHP, 4 năm kinh nghiệm.\nKỸ NĂNG\nPHP, Laravel, MySQL, REST API, Docker, Git, Redis\nKINH NGHIỆM\nLập trình viên Backend — Công ty Thương mại Sao Mai (2021 – nay)\n- Phát triển hệ thống quản lý đơn hàng bằng Laravel phục vụ 200 cửa hàng.\n- Tối ưu truy vấn MySQL, giảm thời gian phản hồi API từ 800ms xuống 200ms.\nHỌC VẤN\nĐại học Công nghệ, ĐHQG Hà Nội (2016 – 2020)"],
        "ungvien.frontend@jobspot.test" => ["Phạm Minh Khang", "TP. Hồ Chí Minh", ["Frontend", "Full Stack"],
            "Lập trình viên Frontend, 2 năm kinh nghiệm.\nKỸ NĂNG\nJavaScript, React, HTML, CSS, TypeScript, Git, Figma\nKINH NGHIỆM\nLập trình viên Frontend — Studio Ánh Dương (2023 – nay)\n- Xây dựng trang thương mại điện tử bằng React, điểm Lighthouse 95.\nHỌC VẤN\nĐại học Khoa học Tự nhiên TP.HCM (2019 – 2023)"],
        "ungvien.devops@jobspot.test" => ["Nguyễn Đức Thịnh", "Đà Nẵng", ["DevOps", "đám mây"],
            "Kỹ sư DevOps, 4 năm kinh nghiệm.\nKỸ NĂNG\nDocker, Kubernetes, CI/CD, Linux, AWS, Terraform, Git\nKINH NGHIỆM\nKỹ sư DevOps — Công ty Giải pháp Số Miền Trung (2021 – nay)\n- Chuyển 20 dịch vụ lên Kubernetes, rút thời gian triển khai từ 2 giờ xuống 10 phút.\n- Xây dựng pipeline CI/CD cho 6 nhóm phát triển.\nHỌC VẤN\nTrường ĐH CNTT & TT Việt - Hàn (2016 – 2020)"],
        "ungvien.qa@jobspot.test" => ["Võ Thị Mai Anh", "Huế", ["kiểm thử"],
            "Kỹ sư kiểm thử, 2 năm kinh nghiệm.\nKỸ NĂNG\nSelenium, Jira, SQL, Postman, Testing, Git\nKINH NGHIỆM\nKỹ sư QA — Công ty Phần mềm Sông Hương (2023 – nay)\n- Viết 400 kịch bản kiểm thử, tự động hoá 60% kiểm thử hồi quy bằng Selenium.\nHỌC VẤN\nĐại học Khoa học Huế (2019 – 2023)"],
        "ungvien.data@jobspot.test" => ["Đặng Hải Yến", "Hà Nội", ["phân tích dữ liệu"],
            "Chuyên viên phân tích dữ liệu, 3 năm kinh nghiệm.\nKỸ NĂNG\nSQL, Python, Excel, Power BI, Pandas\nKINH NGHIỆM\nChuyên viên dữ liệu — Chuỗi bán lẻ Hoa Sen (2022 – nay)\n- Xây dựng dashboard doanh thu trên Power BI cho 40 cửa hàng.\nHỌC VẤN\nĐại học Kinh tế Quốc dân (2018 – 2022)"],
        "ungvien.uiux@jobspot.test" => ["Huỳnh Gia Hân", "TP. Hồ Chí Minh", ["UI/UX", "thiết kế"],
            "Nhà thiết kế UI/UX, 3 năm kinh nghiệm.\nKỸ NĂNG\nFigma, Photoshop, Illustrator, Prototyping, UI/UX Design\nKINH NGHIỆM\nUI/UX Designer — Công ty Sản phẩm số Mây Trắng (2022 – nay)\n- Thiết kế lại ứng dụng ngân hàng số, tăng tỉ lệ hoàn tất đăng ký thêm 18%.\nHỌC VẤN\nĐại học Kiến trúc TP.HCM (2017 – 2022)"],
        "ungvien.marketing@jobspot.test" => ["Bùi Thanh Tâm", "Đà Nẵng", ["Marketing"],
            "Chuyên viên Marketing số, 2 năm kinh nghiệm.\nKỸ NĂNG\nSEO, Facebook Ads, Google Ads, Content Marketing, Excel\nKINH NGHIỆM\nChuyên viên Marketing — Khu nghỉ dưỡng Biển Mỹ Khê (2023 – nay)\n- Chạy chiến dịch Facebook Ads với ngân sách 200 triệu, tăng 35% lượt đặt phòng.\nHỌC VẤN\nĐại học Kinh tế Đà Nẵng (2019 – 2023)"],
        "ungvien.ba@jobspot.test" => ["Đỗ Minh Quân", "Hà Nội", ["phân tích nghiệp vụ", "Quản lý dự án"],
            "Chuyên viên phân tích nghiệp vụ, 3 năm kinh nghiệm.\nKỸ NĂNG\nSQL, Excel, Jira, Agile, Scrum, Requirement Analysis\nKINH NGHIỆM\nBusiness Analyst — Ngân hàng số Phương Đông (2022 – nay)\n- Viết đặc tả cho 30 tính năng của ứng dụng ngân hàng, phối hợp kiểm thử chấp nhận.\nHỌC VẤN\nHọc viện Ngân hàng (2018 – 2022)"],
        "ungvien.fresher@jobspot.test" => ["Phan Văn Lộc", "Quảng Nam", ["Kỹ sư phần mềm", "Backend"],
            "Sinh viên năm cuối ngành Kỹ thuật phần mềm.\nKỸ NĂNG\nJava, Spring, SQL, Git, HTML, CSS\nDỰ ÁN\n- Hệ thống quản lý thư viện bằng Java Spring, nhóm 4 người, đạt giải Ba hội thi sinh viên.\nHỌC VẤN\nTrường ĐH CNTT & TT Việt - Hàn (2022 – 2026)"],
    ];
    /** Where each candidate's applications end up, in order; spread across the status flow. */
    private const OUTCOMES = [["interview", "reviewing"], ["hired", "submitted"], ["shortlisted", "rejected"], ["submitted"]];

    public static function seed(ApplicationService $apps): array
    {
        $stats = ["candidates" => 0, "cvs" => 0, "applications" => 0];
        // RS-10b: give open posts a deadline 1–7 weeks out (deterministic per post).
        JobPost::where("is_active", true)->whereNull("deadline")->get()->each(
            fn($j) => $j->update(["deadline" => now(config("app.display_timezone"))->addDays(7 + $j->id % 43)->toDateString()]),
        );
        $i = 0;
        foreach (self::CANDIDATES as $email => [$name, $location, $keywords, $cv]) {
            $user = User::firstOrCreate(["email" => $email], [
                "name" => $name,
                "password" => "Demo12345!",
                "role" => "candidate",
                "location" => $location,
                "discoverable" => true,
                "summary" => strtok($cv, "\n"),
            ]);
            // RS-07: preferences built from what each demo candidate is looking for (kept if already set).
            $user->job_preferences ??= [
                "roles" => $keywords,
                "locations" => [$location],
                "employment_types" => ["full_time"],
                "workplaces" => [],
                "salary_min" => null,
                "alert" => true,
            ];
            $user->save();
            $stats["candidates"]++;
            $resume = Resume::where("user_id", $user->id)->where("status", "ready")->first() ?? self::uploadCv($user, $cv);
            if ($resume->status !== "ready") {
                throw new \RuntimeException("Dịch vụ AI chưa phân tích được CV. Hãy chạy dịch vụ ai/ rồi thử lại.");
            }
            $stats["cvs"]++;
            $user->update(["selected_resume_id" => $resume->id]);
            $jobs = JobPost::with("company")->open()
                ->where(fn($q) => collect($keywords)->each(fn($k) => $q->orWhere(fn($w) => $w->search(["title"], $k))))
                ->orderBy("id")->limit(2)->get();
            $outcomes = self::OUTCOMES[$i++ % count(self::OUTCOMES)];
            foreach ($jobs as $n => $job) {
                $application = $apps->apply($user, $job, $resume, "Em rất mong có cơ hội trao đổi thêm về vị trí {$job->title}.");
                if ($application) {
                    self::advance($apps, $application, $outcomes[$n] ?? "submitted");
                    $stats["applications"]++;
                }
            }
        }
        return $stats;
    }

    private static function uploadCv(User $user, string $text): Resume
    {
        $path = "resumes/{$user->id}/cv-demo.txt";
        Storage::disk("local")->put($path, $text);
        $resume = Resume::create(["user_id" => $user->id, "filename" => "CV - {$user->name}.txt", "path" => $path]);
        try {
            ParseResume::dispatchSync($resume->id);
        } catch (\Throwable $e) {
            report($e);
        }
        return $resume->refresh();
    }

    /** Walks the allowed status flow (08-recruitment.md, mục 2) up to $target. */
    private static function advance(ApplicationService $apps, Application $a, string $target): void
    {
        $path = match ($target) {
            "reviewing" => ["reviewing"],
            "shortlisted" => ["reviewing", "shortlisted"],
            "hired" => ["reviewing", "shortlisted", "hired"],
            "rejected" => ["reviewing", "rejected"],
            "interview" => ["shortlisted"],
            default => [],
        };
        foreach ($path as $status) {
            $a = $apps->review($a, $status);
        }
        if ($target === "interview") {
            $apps->scheduleInterview($a, [
                // 09:30 Vietnam time, three days from now, stored in UTC.
                "interview_at" => now(config("app.display_timezone"))->addDays(3)->setTime(9, 30)->utc(),
                "interview_mode" => "online",
                "interview_location" => "https://meet.google.com/jobspot-demo",
                "interview_note" => "Chuẩn bị giới thiệu một dự án bạn tâm đắc.",
            ]);
        }
    }
}
