<?php
use Illuminate\Support\Facades\Route;
use App\Http\Controllers\Web\{AuthController, FileController, NotificationController};
use App\Http\Controllers\Web\Employer;
use App\Http\Controllers\Web\Admin;
// Web portal for employers and admins. Candidates use the Android app (routes/api.php).
Route::get("/", [AuthController::class, "root"]);
Route::middleware("guest")->group(function () {
    Route::get("/login", [AuthController::class, "showLogin"])->name("login");
    Route::get("/register", [AuthController::class, "showRegister"])->name(
        "register",
    );
    Route::get("/forgot-password", [AuthController::class, "showForgot"])->name(
        "password.request",
    );
    Route::get("/reset-password", [AuthController::class, "showReset"])->name(
        "password.reset",
    );
    Route::middleware("throttle:auth")->group(function () {
        Route::post("/login", [AuthController::class, "login"]);
        Route::post("/register", [AuthController::class, "register"]);
        Route::post("/forgot-password", [AuthController::class, "forgot"]);
        Route::post("/reset-password", [AuthController::class, "reset"]);
    });
});
Route::middleware(["auth", "active"])->group(function () {
    Route::post("/logout", [AuthController::class, "logout"])->name("logout");
    Route::get("/notifications", [NotificationController::class, "index"])->name(
        "notifications.index",
    );
    Route::post("/notifications/read-all", [
        NotificationController::class,
        "readAll",
    ])->name("notifications.read-all");
    Route::get("/notifications/{notification}", [
        NotificationController::class,
        "open",
    ])->name("notifications.open");
    Route::get("/files/company-photos/{photo}", [
        FileController::class,
        "companyPhoto",
    ])->name("files.company-photo");
    Route::get("/files/posts/{post}", [FileController::class, "postImage"])->name(
        "files.post-image",
    );
    Route::get("/files/avatars/{user}", [FileController::class, "avatar"])->name(
        "files.avatar",
    );

    Route::middleware("role:employer")
        ->prefix("employer")
        ->name("employer.")
        ->group(function () {
            Route::get("/", Employer\DashboardController::class)->name("dashboard");
            Route::get("/company", [Employer\CompanyController::class, "edit"])->name(
                "company.edit",
            );
            Route::put("/company", [Employer\CompanyController::class, "update"])->name(
                "company.update",
            );
            Route::post("/company/photos", [
                Employer\CompanyController::class,
                "addPhoto",
            ])->name("company.photos.store");
            Route::delete("/company/photos/{photo}", [
                Employer\CompanyController::class,
                "deletePhoto",
            ])->name("company.photos.destroy");

            Route::get("/jobs", [Employer\JobController::class, "index"])->name(
                "jobs.index",
            );
            Route::get("/jobs/create", [Employer\JobController::class, "create"])->name(
                "jobs.create",
            );
            Route::post("/jobs", [Employer\JobController::class, "store"])->name(
                "jobs.store",
            );
            Route::get("/jobs/{job}/edit", [Employer\JobController::class, "edit"])->name(
                "jobs.edit",
            );
            Route::put("/jobs/{job}", [Employer\JobController::class, "update"])->name(
                "jobs.update",
            );
            Route::post("/jobs/{job}/toggle", [
                Employer\JobController::class,
                "toggle",
            ])->name("jobs.toggle");
            Route::get("/jobs/{job}/applicants", [
                Employer\ApplicantController::class,
                "index",
            ])->name("jobs.applicants");

            Route::get("/jobs/{job}/candidates", [
                Employer\TalentController::class,
                "index",
            ])->name("jobs.candidates");
            Route::get("/jobs/{job}/candidates/{user}", [
                Employer\TalentController::class,
                "show",
            ])->name("jobs.candidates.show");
            Route::post("/jobs/{job}/candidates/{user}/invite", [
                Employer\TalentController::class,
                "invite",
            ])->name("jobs.candidates.invite");
            Route::post("/applications/{application}/interview", [
                Employer\ApplicantController::class,
                "schedule",
            ])->name("applications.interview");

            Route::get("/applications/{application}", [
                Employer\ApplicantController::class,
                "show",
            ])->name("applications.show");
            Route::patch("/applications/{application}", [
                Employer\ApplicantController::class,
                "review",
            ])->name("applications.review");
            Route::get("/applications/{application}/resume", [
                Employer\ApplicantController::class,
                "download",
            ])->name("applications.resume");
            Route::post("/applications/{application}/message", [
                Employer\ApplicantController::class,
                "message",
            ])->name("applications.message");

            Route::get("/conversations", [
                Employer\ConversationController::class,
                "index",
            ])->name("conversations.index");
            Route::get("/conversations/{conversation}", [
                Employer\ConversationController::class,
                "show",
            ])->name("conversations.show");
            Route::get("/conversations/{conversation}/messages", [
                Employer\ConversationController::class,
                "poll",
            ])->name("conversations.poll");
            Route::post("/conversations/{conversation}/messages", [
                Employer\ConversationController::class,
                "send",
            ])->name("conversations.send");
            Route::delete("/conversations/{conversation}", [
                Employer\ConversationController::class,
                "archive",
            ])->name("conversations.archive");
            Route::get("/resumes/{resume}", [
                Employer\ConversationController::class,
                "resume",
            ])->name("resumes.download");

            Route::get("/posts", [Employer\PostController::class, "index"])->name(
                "posts.index",
            );
            Route::post("/posts", [Employer\PostController::class, "store"])->name(
                "posts.store",
            );
            Route::get("/posts/{post}", [Employer\PostController::class, "show"])->name(
                "posts.show",
            );
            Route::post("/posts/{post}/comments", [
                Employer\PostController::class,
                "comment",
            ])->name("posts.comment");
            Route::delete("/posts/{post}", [
                Employer\PostController::class,
                "destroy",
            ])->name("posts.destroy");
        });

    Route::middleware("role:admin")
        ->prefix("admin")
        ->name("admin.")
        ->group(function () {
            Route::get("/", Admin\DashboardController::class)->name("dashboard");
            Route::get("/users", [Admin\UserController::class, "index"])->name(
                "users.index",
            );
            Route::post("/users/{user}/toggle", [
                Admin\UserController::class,
                "toggle",
            ])->name("users.toggle");
            Route::get("/jobs", [Admin\JobController::class, "index"])->name(
                "jobs.index",
            );
            Route::post("/jobs/{job}/toggle", [
                Admin\JobController::class,
                "toggle",
            ])->name("jobs.toggle");
            Route::get("/posts", [Admin\PostController::class, "index"])->name(
                "posts.index",
            );
            Route::delete("/posts/{post}", [
                Admin\PostController::class,
                "destroy",
            ])->name("posts.destroy");
            Route::delete("/comments/{comment}", [
                Admin\PostController::class,
                "destroyComment",
            ])->name("comments.destroy");
        });
});
