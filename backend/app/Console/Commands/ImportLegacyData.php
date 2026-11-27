<?php
namespace App\Console\Commands;

use Illuminate\Console\Command;
use Illuminate\Support\Facades\DB;

/**
 * Copies users, companies, job posts, follows, saved jobs and chats from the
 * old "cuoiky" Laravel 9 database (Spatie roles, `posts` = job posts) into
 * this schema. Safe to re-run: rows are matched by email / owner / title.
 */
class ImportLegacyData extends Command
{
    protected $signature = "app:import-legacy
        {--database=cuoiky : Legacy MySQL database name (same server as DB_*)}
        {--all-posts : Import every legacy post instead of one per company + title}";

    protected $description = "Import data from the old cuoiky database";

    private const ROLES = [
        "admin" => "admin",
        "author" => "employer",
        "user" => "candidate",
    ];

    private const EMPLOYMENT = [
        "full time" => "full_time",
        "part time" => "part_time",
        "tnternship" => "internship",
        "internship" => "internship",
        "trainneship" => "apprenticeship",
        "volunter" => "volunteer",
        "freelance" => "contract",
    ];

    private const LEVELS = [
        "entry level" => "Junior",
        "junior level" => "Junior",
        "mid level" => "Senior",
        "senior level" => "Senior",
        "top level" => "Leader",
    ];

    // Title keyword => [app category, technical skills]
    private const TITLES = [
        "laravel" => ["Programmer", ["PHP", "Laravel", "MySQL"]],
        "frontend" => ["Programmer", ["JavaScript", "React", "HTML", "CSS"]],
        "backend" => ["Programmer", ["Node.js", "SQL", "REST API"]],
        "full stack" => ["Programmer", ["JavaScript", "Node.js", "React", "SQL"]],
        "mobile" => ["Programmer", ["Kotlin", "Android", "Swift"]],
        "software" => ["Programmer", ["Java", "Git", "OOP"]],
        "devsecops" => ["Technology", ["Docker", "Kubernetes", "Security", "CI/CD"]],
        "devops" => ["Technology", ["Docker", "Kubernetes", "CI/CD", "Linux"]],
        "cloud" => ["Technology", ["AWS", "Azure", "Docker"]],
        "qa" => ["Technology", ["Testing", "Selenium", "Jira"]],
        "cyber" => ["Technology", ["Security", "Networking", "Linux"]],
        "data" => ["Technology", ["SQL", "Python", "Excel", "Power BI"]],
        "business analyst" => ["Finance", ["Requirement Analysis", "SQL", "Excel"]],
        "ui/ux" => ["Design", ["Figma", "UI/UX Design", "Prototyping"]],
        "graphic" => ["Design", ["Photoshop", "Illustrator"]],
        "designer" => ["Design", ["Figma", "Photoshop"]],
        "marketing" => ["Marketing", ["SEO", "Content Marketing", "Facebook Ads"]],
        "project manager" => ["Other", ["Agile", "Scrum", "Jira"]],
    ];

    // Legacy data is English; the app is for Vietnamese users.
    private const VI_TITLES = [
        "PHP Laravel Developer" => "Lập trình viên PHP Laravel",
        "Marketing Expert" => "Chuyên viên Marketing",
        "Professional Designer" => "Nhà thiết kế chuyên nghiệp",
        "Data Analyst" => "Chuyên viên phân tích dữ liệu",
        "Project Manager" => "Quản lý dự án",
        "Frontend Developer" => "Lập trình viên Frontend",
        "Backend Developer" => "Lập trình viên Backend",
        "UI/UX Designer" => "Nhà thiết kế UI/UX",
        "Software Engineer" => "Kỹ sư phần mềm",
        "Graphic Designer" => "Nhà thiết kế đồ hoạ",
        "Business Analyst" => "Chuyên viên phân tích nghiệp vụ",
        "Mobile Developer" => "Lập trình viên di động",
        "DevOps Engineer" => "Kỹ sư DevOps",
        "QA Engineer" => "Kỹ sư kiểm thử (QA)",
        "DevSecOps Engineer" => "Kỹ sư DevSecOps",
        "Cybersecurity Analyst" => "Chuyên viên an ninh mạng",
        "Full Stack Developer" => "Lập trình viên Full Stack",
        "Cloud Engineer" => "Kỹ sư điện toán đám mây",
        "Marketing manager" => "Trưởng phòng Marketing",
        "Management" => "Quản lý",
    ];

    private const VI_SKILLS = [
        "Team player" => "Tinh thần đồng đội",
        "Active listener" => "Lắng nghe chủ động",
        "Communication skills" => "Kỹ năng giao tiếp",
        "Leadership" => "Lãnh đạo",
        "Teamwork" => "Làm việc nhóm",
        "Problem-solving" => "Giải quyết vấn đề",
        "Adaptability" => "Khả năng thích nghi",
        "Time management" => "Quản lý thời gian",
        "Security" => "Bảo mật",
        "Networking" => "Mạng máy tính",
        "Testing" => "Kiểm thử",
        "Requirement Analysis" => "Phân tích yêu cầu",
        "Prototyping" => "Thiết kế mẫu",
        "Content Marketing" => "Marketing nội dung",
        "UI/UX Design" => "Thiết kế UI/UX",
        "OOP" => "Lập trình hướng đối tượng",
    ];

    private const VI_INDUSTRIES = [
        "IT & Telecommunication" => "Công nghệ thông tin - Viễn thông",
        "Marketing / Advertising" => "Marketing - Quảng cáo",
        "General Mgmt" => "Quản trị doanh nghiệp",
        "Banking / Insurance /Financial Services" => "Ngân hàng - Bảo hiểm - Tài chính",
        "Construction / Engineering / Architects" => "Xây dựng - Kỹ thuật - Kiến trúc",
        "Creative / Graphics / Designing" => "Sáng tạo - Đồ hoạ - Thiết kế",
        "Social work" => "Công tác xã hội",
        "hospitality" => "Nhà hàng - Khách sạn",
        "journalism-editor-media" => "Báo chí - Biên tập - Truyền thông",
        "Agriculture + Livestock" => "Nông nghiệp - Chăn nuôi",
        "Teaching profession" => "Giáo dục - Đào tạo",
        "Engineer" => "Kỹ thuật",
        "Sales" => "Kinh doanh - Bán hàng",
        "Leadership" => "Quản lý - Lãnh đạo",
        "Web development" => "Phát triển web",
        "Mobile App" => "Ứng dụng di động",
        "E-Commerce" => "Thương mại điện tử",
        "Others" => "Khác",
    ];

    private const VI_EDUCATION = [
        "High School" => "Tốt nghiệp THPT",
        "Bachelors" => "Cử nhân",
        "Masters" => "Thạc sĩ",
        "SEE Mid School" => "Trung học cơ sở",
        "Other" => "Không yêu cầu",
    ];

    private const VI_PROVINCES = [
        "An Giang" => "An Giang", "Ba Ria - Vung Tau" => "Bà Rịa - Vũng Tàu", "Bac Giang" => "Bắc Giang",
        "Bac Kan" => "Bắc Kạn", "Bac Lieu" => "Bạc Liêu", "Bac Ninh" => "Bắc Ninh", "Ben Tre" => "Bến Tre",
        "Binh Dinh" => "Bình Định", "Binh Duong" => "Bình Dương", "Binh Phuoc" => "Bình Phước",
        "Binh Thuan" => "Bình Thuận", "Ca Mau" => "Cà Mau", "Can Tho" => "Cần Thơ", "Cao Bang" => "Cao Bằng",
        "Da Nang" => "Đà Nẵng", "Dak Lak" => "Đắk Lắk", "Dak Nong" => "Đắk Nông", "Dien Bien" => "Điện Biên",
        "Dong Nai" => "Đồng Nai", "Dong Thap" => "Đồng Tháp", "Gia Lai" => "Gia Lai", "Ha Giang" => "Hà Giang",
        "Ha Nam" => "Hà Nam", "Ha Noi" => "Hà Nội", "Ha Tinh" => "Hà Tĩnh", "Hai Duong" => "Hải Dương",
        "Hai Phong" => "Hải Phòng", "Hau Giang" => "Hậu Giang", "Ho Chi Minh" => "TP. Hồ Chí Minh",
        "Hoa Binh" => "Hoà Bình", "Hung Yen" => "Hưng Yên", "Khanh Hoa" => "Khánh Hoà", "Kien Giang" => "Kiên Giang",
        "Kon Tum" => "Kon Tum", "Lai Chau" => "Lai Châu", "Lam Dong" => "Lâm Đồng", "Lang Son" => "Lạng Sơn",
        "Lao Cai" => "Lào Cai", "Long An" => "Long An", "Nam Dinh" => "Nam Định", "Nghe An" => "Nghệ An",
        "Ninh Binh" => "Ninh Bình", "Ninh Thuan" => "Ninh Thuận", "Phu Tho" => "Phú Thọ", "Phu Yen" => "Phú Yên",
        "Quang Binh" => "Quảng Bình", "Quang Nam" => "Quảng Nam", "Quang Ngai" => "Quảng Ngãi",
        "Quang Ninh" => "Quảng Ninh", "Quang Tri" => "Quảng Trị", "Soc Trang" => "Sóc Trăng", "Son La" => "Sơn La",
        "Tay Ninh" => "Tây Ninh", "Thai Binh" => "Thái Bình", "Thai Nguyen" => "Thái Nguyên",
        "Thanh Hoa" => "Thanh Hoá", "Thua Thien Hue" => "Thừa Thiên Huế", "Tien Giang" => "Tiền Giang",
        "Tra Vinh" => "Trà Vinh", "Tuyen Quang" => "Tuyên Quang", "Vinh Long" => "Vĩnh Long",
        "Vinh Phuc" => "Vĩnh Phúc", "Yen Bai" => "Yên Bái",
    ];

    private int $polished = 0;
    /** legacy user id => new user id */
    private array $users = [];
    /** legacy company id => new company id */
    private array $companies = [];
    /** "legacyCompanyId|title" => new job id */
    private array $jobs = [];

    public function handle(): int
    {
        config([
            "database.connections.legacy" => array_merge(
                config("database.connections.mysql"),
                ["database" => $this->option("database")],
            ),
        ]);
        $old = DB::connection("legacy");
        try {
            $old->getPdo();
        } catch (\Throwable $e) {
            $this->error("Cannot open legacy database: " . $e->getMessage());
            return 1;
        }

        DB::transaction(function () use ($old) {
            $this->localizeExisting();
            $this->importUsers($old);
            $this->importCompanies($old);
            $this->importJobs($old);
            $this->importFollowsAndSaved($old);
            $this->importChats($old);
            $this->polished = \App\Console\LegacyJobPolish::run();
        });

        $this->info(sprintf(
            "Imported/matched %d users, %d companies, %d jobs.",
            count($this->users),
            count($this->companies),
            count(array_unique($this->jobs)),
        ));
        $this->line("Rewrote {$this->polished} seeded job posts into coherent Vietnamese ads.");
        $this->line("Legacy accounts keep their old passwords.");
        $this->line("Job applications were skipped: they have no CV to attach.");
        return 0;
    }

    private function importUsers($old): void
    {
        $roles = $old->table("model_has_roles")
            ->join("roles", "roles.id", "=", "model_has_roles.role_id")
            ->pluck("roles.name", "model_has_roles.model_id");
        foreach ($old->table("users")->orderBy("id")->get() as $u) {
            $email = strtolower(trim($u->email));
            $existing = DB::table("users")->where("email", $email)->value("id");
            if ($existing) {
                $this->users[$u->id] = $existing;
                continue;
            }
            // Insert through the query builder so the bcrypt hash is kept as is.
            $this->users[$u->id] = DB::table("users")->insertGetId([
                "name" => $u->name,
                "email" => $email,
                "password" => $u->password,
                "role" => self::ROLES[$roles[$u->id] ?? "user"] ?? "candidate",
                "google_id" => $u->google_id ?: null,
                "location" => "Việt Nam",
                "preferences" => json_encode(["notifications" => true, "dark_mode" => false]),
                "created_at" => $u->created_at ?? now(),
                "updated_at" => $u->updated_at ?? now(),
            ]);
        }
    }

    private function importCompanies($old): void
    {
        $rows = $old->table("companies")
            ->leftJoin("company_categories", "company_categories.id", "=", "companies.company_category_id")
            ->select("companies.*", "company_categories.category_name")
            ->orderBy("companies.id")
            ->get();
        foreach ($rows as $c) {
            $owner = $this->users[$c->user_id] ?? null;
            if (!$owner) {
                continue;
            }
            // An employer owns exactly one company here.
            DB::table("users")->where("id", $owner)->where("role", "candidate")->update(["role" => "employer"]);
            $existing = DB::table("companies")->where("user_id", $owner)->value("id");
            if ($existing) {
                $this->companies[$c->id] = $existing;
                continue;
            }
            $this->companies[$c->id] = DB::table("companies")->insertGetId([
                "user_id" => $owner,
                "name" => $c->title,
                "description" => $c->description,
                "website" => $c->website,
                "location" => "Việt Nam",
                "industry" => $this->industry((string) $c->category_name),
                "logo_url" => $c->logo,
                "created_at" => $c->created_at ?? now(),
                "updated_at" => $c->updated_at ?? now(),
            ]);
        }
    }

    private function importJobs($old): void
    {
        $all = $this->option("all-posts");
        foreach ($old->table("posts")->orderByDesc("id")->cursor() as $p) {
            $company = $this->companies[$p->company_id] ?? null;
            if (!$company) {
                continue;
            }
            $key = $p->company_id . "|" . $p->job_title;
            if (!$all && isset($this->jobs[$key])) {
                // Keep a pointer so saved-job rows of duplicates still resolve.
                $this->jobs["post:" . $p->id] = $this->jobs[$key];
                continue;
            }
            $existing = $all
                ? null
                : DB::table("job_posts")->where("company_id", $company)->where("title", self::VI_TITLES[$p->job_title] ?? $p->job_title)->value("id");
            $id = $existing ?: DB::table("job_posts")->insertGetId($this->job($p, $company));
            $this->jobs[$key] ??= $id;
            $this->jobs["post:" . $p->id] = $id;
        }
    }

    private function job(object $p, int $company): array
    {
        [$category, $tech] = ["Other", []];
        $title = strtolower($p->job_title);
        foreach (self::TITLES as $needle => $match) {
            if (str_contains($title, $needle)) {
                [$category, $tech] = $match;
                break;
            }
        }
        $soft = array_filter(array_map("trim", explode(",", (string) $p->skills)));
        [$min, $max] = $this->salary((string) $p->salary);
        preg_match("/\d+/", (string) $p->experience, $years);

        return [
            "company_id" => $company,
            "title" => self::VI_TITLES[$p->job_title] ?? $p->job_title,
            "description" => $this->plain((string) $p->specifications) ?: $p->job_title,
            "skills" => json_encode($this->skills([...$tech, ...$soft]), JSON_UNESCAPED_UNICODE),
            "location" => $this->province((string) $p->job_location),
            "employment_type" => self::EMPLOYMENT[strtolower(trim($p->employment_type))] ?? "full_time",
            "salary_min" => $min,
            "salary_max" => $max,
            "currency" => "USD",
            "experience_years" => (float) ($years[0] ?? 0),
            "level" => self::LEVELS[strtolower(trim($p->job_level))] ?? "Junior",
            "category" => $category,
            "workplace" => "on_site",
            "requirements" => sprintf(
                "Học vấn: %s. Kinh nghiệm: %s. Số lượng tuyển: %d.",
                self::VI_EDUCATION[$p->education_level] ?? $p->education_level,
                $this->experience((string) $p->experience),
                $p->vacancy_count,
            ),
            "is_active" => true,
            "created_at" => $p->created_at ?? now(),
            "updated_at" => $p->updated_at ?? now(),
        ];
    }

    private function province(string $name): string
    {
        $key = trim(preg_replace("/\s+(Province|City)$/", "", trim($name)));
        return self::VI_PROVINCES[$key] ?? $name;
    }

    private function industry(string $name): ?string
    {
        $name = trim($name);
        return $name === "" ? null : self::VI_INDUSTRIES[$name] ?? $name;
    }

    private function skills(array $skills): array
    {
        return array_values(array_unique(array_map(fn($s) => self::VI_SKILLS[$s] ?? $s, $skills)));
    }

    /** "2 years" => "2 năm", "More than 5+ year" => "Trên 5 năm" */
    private function experience(string $text): string
    {
        if (stripos($text, "intern") !== false) {
            return "Thực tập";
        }
        preg_match("/\d+/", $text, $n);
        if (!$n) {
            return $text;
        }
        return (stripos($text, "more") !== false ? "Trên " : "") . $n[0] . " năm";
    }

    /** Rows imported before translation was added get translated in place. */
    private function localizeExisting(): void
    {
        foreach (DB::table("companies")->whereIn("industry", array_keys(self::VI_INDUSTRIES))->get() as $c) {
            DB::table("companies")->where("id", $c->id)->update(["industry" => $this->industry($c->industry)]);
        }
        $edu = self::VI_EDUCATION;
        foreach (DB::table("job_posts")->whereIn("title", array_keys(self::VI_TITLES))->get() as $j) {
            $req = preg_replace_callback(
                "/Học vấn: (.*?)\. Kinh nghiệm: (.*?)\. /u",
                fn($m) => "Học vấn: " . ($edu[$m[1]] ?? $m[1]) . ". Kinh nghiệm: " . $this->experience($m[2]) . ". ",
                (string) $j->requirements,
            );
            DB::table("job_posts")->where("id", $j->id)->update([
                "title" => self::VI_TITLES[$j->title],
                "location" => $this->province($j->location),
                "skills" => json_encode($this->skills(json_decode($j->skills, true) ?: []), JSON_UNESCAPED_UNICODE),
                "requirements" => $req,
            ]);
        }
    }

    /** "20k - 50k" => [20000, 50000]; "2000" => [2000, 2000] */
    private function salary(string $s): array
    {
        preg_match_all("/(\d+(?:\.\d+)?)\s*(k)?/i", $s, $m, PREG_SET_ORDER);
        $values = array_map(fn($x) => (int) round($x[1] * (empty($x[2]) ? 1 : 1000)), $m);
        if (!$values) {
            return [null, null];
        }
        return [min($values), max($values)];
    }

    private function plain(string $html): string
    {
        $html = preg_replace("~</(h\d|p|li|ul)>~i", "\n", $html);
        $html = preg_replace("~<li[^>]*>~i", "• ", $html);
        $text = html_entity_decode(strip_tags($html), ENT_QUOTES | ENT_HTML5, "UTF-8");
        $lines = array_filter(array_map("trim", explode("\n", $text)), "strlen");
        return implode("\n", $lines);
    }

    private function importFollowsAndSaved($old): void
    {
        foreach ($old->table("follows")->where("status", "accepted")->get() as $f) {
            $user = $this->users[$f->follower_id] ?? null;
            $company = $this->companies[$f->company_id] ?? null;
            if ($user && $company) {
                DB::table("company_follows")->insertOrIgnore(["user_id" => $user, "company_id" => $company]);
            }
        }
        foreach ($old->table("post_user")->get() as $s) {
            $user = $this->users[$s->user_id] ?? null;
            $job = $this->jobs["post:" . $s->post_id] ?? null;
            if ($user && $job) {
                DB::table("saved_jobs")->insertOrIgnore(["user_id" => $user, "job_post_id" => $job]);
            }
        }
    }

    private function importChats($old): void
    {
        $roles = DB::table("users")->whereIn("id", $this->users)->pluck("role", "id");
        foreach ($old->table("conversations")->orderBy("id")->get() as $c) {
            $members = $old->table("conversation_members")->where("conversation_id", $c->id)->pluck("user_id")
                ->map(fn($id) => $this->users[$id] ?? null)->filter();
            $candidate = $members->first(fn($id) => ($roles[$id] ?? null) === "candidate");
            $employer = $members->first(fn($id) => ($roles[$id] ?? null) === "employer");
            if (!$candidate || !$employer) {
                continue; // Only candidate <-> employer chats exist in the new app.
            }
            $pair = ["candidate_id" => $candidate, "employer_id" => $employer];
            if (DB::table("conversations")->where($pair)->exists()) {
                continue;
            }
            $id = DB::table("conversations")->insertGetId($pair + [
                "created_at" => $c->created_at ?? now(),
                "updated_at" => $c->updated_at ?? now(),
            ]);
            foreach ($old->table("messages")->where("conversation_id", $c->id)->orderBy("id")->get() as $m) {
                $sender = $this->users[$m->sender_id] ?? null;
                if (!$sender || trim((string) $m->content) === "") {
                    continue;
                }
                DB::table("messages")->insert([
                    "conversation_id" => $id,
                    "user_id" => $sender,
                    "body" => $m->content,
                    "read_at" => $m->created_at ?? now(),
                    "created_at" => $m->created_at ?? now(),
                    "updated_at" => $m->updated_at ?? now(),
                ]);
            }
            DB::table("conversations")->where("id", $id)->update([
                "updated_at" => $old->table("messages")->where("conversation_id", $c->id)->max("created_at") ?? now(),
            ]);
        }
    }
}
