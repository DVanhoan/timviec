<?php
use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;
return new class extends Migration {
    public function up(): void
    {
        Schema::table("users", function (Blueprint $t) {
            $t->string("google_id")->nullable()->unique();
            $t->string("phone")->nullable();
            $t->date("date_of_birth")->nullable();
            $t->string("gender")->nullable();
            $t->string("avatar")->nullable();
            $t->json("skills")->nullable();
            $t->json("preferences")->nullable();
        });
        Schema::table("companies", function (Blueprint $t) {
            $t->string("industry")->nullable();
            $t->string("employee_size")->nullable();
            $t->string("company_type")->nullable();
            $t->unsignedSmallInteger("founded_year")->nullable();
            $t->string("specialization")->nullable();
            $t->string("logo_url")->nullable();
        });
        Schema::table("job_posts", function (Blueprint $t) {
            $t->string("workplace")->default("on_site");
            $t->string("category")->default("Technology");
            $t->string("level")->default("Junior");
            $t->text("requirements")->nullable();
            $t->text("benefits")->nullable();
            $t->string("currency", 3)->default("VND");
        });
        Schema::create("profile_entries", function (Blueprint $t) {
            $t->id();
            $t->foreignId("user_id")->constrained()->cascadeOnDelete();
            $t->string("kind");
            $t->json("data");
            $t->timestamps();
            $t->index(["user_id", "kind"]);
        });
        Schema::create("company_follows", function (Blueprint $t) {
            $t->foreignId("user_id")->constrained()->cascadeOnDelete();
            $t->foreignId("company_id")->constrained()->cascadeOnDelete();
            $t->primary(["user_id", "company_id"]);
        });
        Schema::create("posts", function (Blueprint $t) {
            $t->id();
            $t->foreignId("user_id")->constrained()->cascadeOnDelete();
            $t->foreignId("job_post_id")
                ->nullable()
                ->constrained()
                ->nullOnDelete();
            $t->string("title");
            $t->text("body");
            $t->string("image")->nullable();
            $t->timestamps();
        });
        Schema::create("post_likes", function (Blueprint $t) {
            $t->foreignId("user_id")->constrained()->cascadeOnDelete();
            $t->foreignId("post_id")->constrained()->cascadeOnDelete();
            $t->primary(["user_id", "post_id"]);
        });
        Schema::create("post_comments", function (Blueprint $t) {
            $t->id();
            $t->foreignId("user_id")->constrained()->cascadeOnDelete();
            $t->foreignId("post_id")->constrained()->cascadeOnDelete();
            $t->text("body");
            $t->timestamps();
        });
        Schema::create("conversations", function (Blueprint $t) {
            $t->id();
            $t->foreignId("candidate_id")
                ->constrained("users")
                ->cascadeOnDelete();
            $t->foreignId("employer_id")
                ->constrained("users")
                ->cascadeOnDelete();
            $t->timestamps();
            $t->unique(["candidate_id", "employer_id"]);
        });
        Schema::create("messages", function (Blueprint $t) {
            $t->id();
            $t->foreignId("conversation_id")->constrained()->cascadeOnDelete();
            $t->foreignId("user_id")->constrained()->cascadeOnDelete();
            $t->text("body")->nullable();
            $t->foreignId("resume_id")
                ->nullable()
                ->constrained()
                ->restrictOnDelete();
            $t->timestamp("read_at")->nullable();
            $t->timestamps();
        });
        Schema::create("user_notifications", function (Blueprint $t) {
            $t->id();
            $t->foreignId("user_id")->constrained()->cascadeOnDelete();
            $t->string("title");
            $t->text("body");
            $t->string("type");
            $t->unsignedBigInteger("target_id")->nullable();
            $t->timestamp("read_at")->nullable();
            $t->timestamps();
        });
        Schema::create("password_reset_tokens", function (Blueprint $t) {
            $t->string("email")->primary();
            $t->string("token");
            $t->timestamp("created_at")->nullable();
        });
    }
    public function down(): void
    {
        foreach (
            [
                "password_reset_tokens",
                "user_notifications",
                "messages",
                "conversations",
                "post_comments",
                "post_likes",
                "posts",
                "company_follows",
                "profile_entries",
            ]
            as $table
        ) {
            Schema::dropIfExists($table);
        }
        Schema::table(
            "job_posts",
            fn(Blueprint $t) => $t->dropColumn([
                "workplace",
                "category",
                "level",
                "requirements",
                "benefits",
                "currency",
            ]),
        );
        Schema::table(
            "companies",
            fn(Blueprint $t) => $t->dropColumn([
                "industry",
                "employee_size",
                "company_type",
                "founded_year",
                "specialization",
                "logo_url",
            ]),
        );
        Schema::table(
            "users",
            fn(Blueprint $t) => $t->dropColumn([
                "google_id",
                "phone",
                "date_of_birth",
                "gender",
                "avatar",
                "skills",
                "preferences",
            ]),
        );
    }
};
