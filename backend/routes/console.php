<?php
use Illuminate\Support\Facades\Artisan;
use App\Models\{JobPost, User, UserNotification};
use Illuminate\Support\Facades\Schedule;
Artisan::command("app:create-admin {email} {name}", function () {
    $email = strtolower($this->argument("email"));
    if (User::where("email", $email)->exists()) {
        $this->error("Email exists");
        return 1;
    }
    $password = $this->secret("Password 12+ characters");
    if (strlen($password ?? "") < 12) {
        $this->error("Password too short");
        return 1;
    }
    User::create([
        "email" => $email,
        "name" => $this->argument("name"),
        "password" => $password,
        "role" => "admin",
    ]);
    return 0;
});

Artisan::command("app:demo", function () {
    if (!app()->environment("local", "testing")) {
        $this->error("Demo data is only allowed in local/testing.");
        return 1;
    }
    \App\Console\DemoData::seed();
    try {
        $stats = \App\Console\DemoRecruitment::seed(app(\App\Services\ApplicationService::class));
        $this->info(
            "Ứng viên demo: {$stats["candidates"]}, CV đã phân tích: {$stats["cvs"]}, đơn mới: {$stats["applications"]}.",
        );
    } catch (\Throwable $e) {
        $this->warn("Bỏ qua ứng viên và đơn demo: " . $e->getMessage());
        $this->warn("Chạy dịch vụ ai/ (python scripts/run-dev.py) rồi chạy lại php artisan app:demo.");
    }
    $this->info("Password Demo12345! for every demo account:");
    $this->info("  App (Android): candidate@jobspot.test, ungvien.*@jobspot.test (10 ứng viên có CV và đơn)");
    $this->info(
        "  Web " . url("/login") . ": employer@jobspot.test, admin@jobspot.test",
    );
    $this->info("Upload scripts/sample-cv.txt in the app to exercise real AI parsing.");
    return 0;
});

// RB-13: switch off posts whose deadline has passed and tell the employer.
Artisan::command("app:close-expired-jobs", function () {
    $jobs = JobPost::with("company")->where("is_active", true)
        ->whereNotNull("deadline")->whereDate("deadline", "<", JobPost::today())->get();
    foreach ($jobs as $job) {
        $job->update(["is_active" => false]);
        UserNotification::deliver(
            $job->company->user_id,
            "Tin đã hết hạn",
            $job->title . " đã quá hạn nộp hồ sơ (" . $job->deadline->format("d/m/Y") . ") và được đóng tự động.",
            "applicants",
            $job->id,
        );
    }
    $this->info("Đã đóng {$jobs->count()} tin quá hạn.");
    return 0;
})->purpose("Đóng các tin đã quá hạn nộp hồ sơ");
Schedule::command("app:close-expired-jobs")->dailyAt("00:05")->timezone(config("app.display_timezone"));
