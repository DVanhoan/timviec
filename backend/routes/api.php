<?php
use Illuminate\Support\Facades\Route;
use App\Http\Controllers\Api\{
    AccountController,
    ApplicationController,
    AuthController,
    CommunityController,
    ConversationController,
    InterviewController,
    JobPreferenceController,
    JobController,
    NotificationController,
    ProfileController,
    ResumeController,
    SavedJobController,
};
// Mobile API: candidates only. Employers and admins use the web portal (routes/web.php).
Route::middleware("throttle:auth")->group(function () {
    Route::post("/register", [AuthController::class, "register"]);
    Route::post("/login", [AuthController::class, "login"]);
    Route::post("/forgot-password", [AccountController::class, "forgot"]);
    Route::post("/reset-password", [AccountController::class, "reset"]);
    Route::post("/auth/google", [AccountController::class, "google"]);
});
Route::middleware([
    "auth:sanctum",
    "active",
    "role:candidate",
    "throttle:api",
])->group(function () {
    Route::get("/me", [AuthController::class, "me"]);
    Route::put("/me", [AuthController::class, "update"]);
    Route::post("/logout", [AuthController::class, "logout"]);
    Route::put("/password", [AccountController::class, "password"]);

    Route::get("/dashboard", [JobController::class, "dashboard"]);
    Route::get("/jobs", [JobController::class, "index"]);
    Route::get("/jobs/{job}", [JobController::class, "show"]);
    Route::get("/jobs/{job}/match", [JobController::class, "match"]);
    Route::get("/recommendations", [JobController::class, "recommend"]);
    Route::get("/job-preferences", [JobPreferenceController::class, "show"]);
    Route::put("/job-preferences", [JobPreferenceController::class, "update"]);
    Route::post("/jobs/{job}/apply", [ApplicationController::class, "store"]);
    Route::get("/applications", [ApplicationController::class, "index"]);
    Route::post("/applications/{application}/interview", [ApplicationController::class, "respondInterview"]);
    Route::get("/applications/{application}", [
        ApplicationController::class,
        "show",
    ]);

    Route::get("/saved-jobs", [SavedJobController::class, "index"]);
    Route::delete("/saved-jobs", [SavedJobController::class, "clear"]);
    Route::post("/jobs/{job}/save", [SavedJobController::class, "store"]);
    Route::delete("/jobs/{job}/save", [SavedJobController::class, "destroy"]);

    Route::post("/resumes", [ResumeController::class, "store"]);
    Route::get("/resumes", [ResumeController::class, "index"]);
    Route::get("/resumes/{resume}", [ResumeController::class, "show"]);
    Route::delete("/resumes/{resume}", [ResumeController::class, "destroy"]);
    Route::post("/resumes/{resume}/select", [ResumeController::class, "select"]);
    Route::put("/resumes/{resume}/analysis", [
        ResumeController::class,
        "analysis",
    ]);
    Route::get("/resumes/{resume}/download", [
        ResumeController::class,
        "download",
    ]);

    Route::get("/profile", [ProfileController::class, "show"]);
    Route::put("/profile", [ProfileController::class, "update"]);
    Route::post("/profile/avatar", [ProfileController::class, "avatar"]);
    Route::get("/users/{user}/avatar", [ProfileController::class, "avatarFile"]);
    Route::put("/preferences", [ProfileController::class, "preferences"]);
    Route::post("/profile/entries", [ProfileController::class, "store"]);
    Route::put("/profile/entries/{entry}", [ProfileController::class, "edit"]);
    Route::delete("/profile/entries/{entry}", [
        ProfileController::class,
        "remove",
    ]);

    Route::get("/companies", [CommunityController::class, "companies"]);
    Route::get("/companies/{company}", [CommunityController::class, "company"]);
    Route::put("/companies/{company}/follow", [
        CommunityController::class,
        "follow",
    ]);
    Route::get("/companies/{company}/photos", [
        CommunityController::class,
        "photos",
    ]);
    Route::get("/company-photos/{photo}", [CommunityController::class, "photo"]);
    Route::get("/posts", [CommunityController::class, "posts"]);
    Route::post("/posts", [CommunityController::class, "createPost"]);
    Route::get("/posts/{post}", [CommunityController::class, "post"]);
    Route::post("/posts/{post}/image", [CommunityController::class, "postImage"]);
    Route::get("/posts/{post}/image", [CommunityController::class, "image"]);
    Route::put("/posts/{post}/like", [CommunityController::class, "like"]);
    Route::get("/posts/{post}/comments", [
        CommunityController::class,
        "comments",
    ]);
    Route::post("/posts/{post}/comments", [
        CommunityController::class,
        "comment",
    ]);

    Route::get("/conversations", [ConversationController::class, "index"]);
    Route::post("/conversations", [ConversationController::class, "start"]);
    Route::get("/conversations/{conversation}/messages", [
        ConversationController::class,
        "messages",
    ]);
    Route::post("/conversations/{conversation}/messages", [
        ConversationController::class,
        "send",
    ]);
    Route::delete("/conversations/{conversation}", [
        ConversationController::class,
        "archive",
    ]);

    Route::get("/notifications", [NotificationController::class, "index"]);
    Route::post("/notifications/read-all", [
        NotificationController::class,
        "readAll",
    ]);
    Route::post("/notifications/{notification}/read", [
        NotificationController::class,
        "read",
    ]);
    Route::delete("/notifications/{notification}", [
        NotificationController::class,
        "delete",
    ]);

    Route::get("/interviews", [InterviewController::class, "index"]);
    Route::post("/interviews", [InterviewController::class, "store"]);
    Route::get("/interviews/{interview}", [InterviewController::class, "show"]);
    Route::post("/interviews/{interview}/answers", [InterviewController::class, "answer"]);
    Route::post("/interviews/{interview}/finish", [InterviewController::class, "finish"]);
    Route::delete("/interviews/{interview}", [InterviewController::class, "destroy"]);
});
