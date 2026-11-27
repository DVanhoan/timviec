<?php
use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;
// docs/ba/08-recruitment.md: RS-10b (deadlines), RS-07 (job preferences and alerts),
// RS-08 (attach a graded practice interview to an application).
return new class extends Migration {
    public function up(): void
    {
        Schema::table("job_posts", function (Blueprint $t) {
            $t->date("deadline")->nullable()->after("is_active");
        });
        Schema::table("users", function (Blueprint $t) {
            $t->json("job_preferences")->nullable();
        });
        Schema::create("job_alerts", function (Blueprint $t) {
            $t->foreignId("user_id")->constrained()->cascadeOnDelete();
            $t->foreignId("job_post_id")->constrained()->cascadeOnDelete();
            $t->float("score")->nullable();
            $t->timestamp("created_at")->nullable();
            $t->primary(["user_id", "job_post_id"]); // RB-15: once per (candidate, job)
        });
        Schema::table("applications", function (Blueprint $t) {
            $t->foreignId("interview_session_id")->nullable()->after("resume_id")->constrained()->nullOnDelete();
        });
    }
    public function down(): void
    {
        Schema::table("applications", fn(Blueprint $t) => $t->dropConstrainedForeignId("interview_session_id"));
        Schema::dropIfExists("job_alerts");
        Schema::table("users", fn(Blueprint $t) => $t->dropColumn("job_preferences"));
        Schema::table("job_posts", fn(Blueprint $t) => $t->dropColumn("deadline"));
    }
};
