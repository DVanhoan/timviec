<?php
use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;
return new class extends Migration {
    public function up(): void
    {
        Schema::create("users", function (Blueprint $t) {
            $t->id();
            $t->string("name");
            $t->string("email")->unique();
            $t->string("password");
            $t->string("role");
            $t->text("summary")->nullable();
            $t->string("location")->nullable();
            $t->boolean("discoverable")->default(false);
            $t->boolean("is_active")->default(true);
            $t->unsignedBigInteger("selected_resume_id")->nullable();
            $t->timestamps();
        });
        Schema::create("personal_access_tokens", function (Blueprint $t) {
            $t->id();
            $t->morphs("tokenable");
            $t->text("name");
            $t->string("token", 64)->unique();
            $t->text("abilities")->nullable();
            $t->timestamp("last_used_at")->nullable();
            $t->timestamp("expires_at")->nullable()->index();
            $t->timestamps();
        });
        Schema::create("companies", function (Blueprint $t) {
            $t->id();
            $t->foreignId("user_id")
                ->unique()
                ->constrained()
                ->cascadeOnDelete();
            $t->string("name");
            $t->text("description")->nullable();
            $t->string("website")->nullable();
            $t->string("location")->nullable();
            $t->timestamps();
        });
        Schema::create("resumes", function (Blueprint $t) {
            $t->id();
            $t->foreignId("user_id")->constrained()->cascadeOnDelete();
            $t->string("filename");
            $t->string("path");
            $t->string("status")->default("pending");
            $t->text("text")->nullable();
            $t->json("analysis")->nullable();
            $t->string("error")->nullable();
            $t->timestamps();
        });
        Schema::create("job_posts", function (Blueprint $t) {
            $t->id();
            $t->foreignId("company_id")->constrained()->cascadeOnDelete();
            $t->string("title");
            $t->text("description");
            $t->json("skills");
            $t->string("location");
            $t->string("employment_type");
            $t->unsignedInteger("salary_min")->nullable();
            $t->unsignedInteger("salary_max")->nullable();
            $t->float("experience_years")->default(0);
            $t->boolean("is_active")->default(true);
            $t->timestamps();
        });
        Schema::create("applications", function (Blueprint $t) {
            $t->id();
            $t->foreignId("user_id")->constrained()->cascadeOnDelete();
            $t->foreignId("job_post_id")->constrained()->cascadeOnDelete();
            $t->foreignId("resume_id")->constrained()->restrictOnDelete();
            $t->string("status")->default("submitted");
            $t->text("cover_letter")->nullable();
            $t->json("analysis_snapshot");
            $t->timestamps();
            $t->unique(["user_id", "job_post_id"]);
        });
        Schema::create("saved_jobs", function (Blueprint $t) {
            $t->foreignId("user_id")->constrained()->cascadeOnDelete();
            $t->foreignId("job_post_id")->constrained()->cascadeOnDelete();
            $t->primary(["user_id", "job_post_id"]);
        });
        Schema::create("jobs", function (Blueprint $t) {
            $t->id();
            $t->string("queue")->index();
            $t->longText("payload");
            $t->unsignedTinyInteger("attempts");
            $t->unsignedInteger("reserved_at")->nullable();
            $t->unsignedInteger("available_at");
            $t->unsignedInteger("created_at");
        });
        Schema::create("failed_jobs", function (Blueprint $t) {
            $t->id();
            $t->string("uuid")->unique();
            $t->text("connection");
            $t->text("queue");
            $t->longText("payload");
            $t->longText("exception");
            $t->timestamp("failed_at")->useCurrent();
        });
    }
    public function down(): void
    {
        foreach (
            [
                "failed_jobs",
                "jobs",
                "saved_jobs",
                "applications",
                "job_posts",
                "resumes",
                "companies",
                "personal_access_tokens",
                "users",
            ]
            as $x
        ) {
            Schema::dropIfExists($x);
        }
    }
};
