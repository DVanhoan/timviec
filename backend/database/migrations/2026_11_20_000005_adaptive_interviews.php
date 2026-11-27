<?php
use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;
// Turn-based interviewer: turns are created one at a time (main question or
// follow-up), and a session can be grounded in a job post and the candidate's CV.
return new class extends Migration {
    public function up(): void
    {
        Schema::table("interview_sessions", function (Blueprint $t) {
            $t->foreignId("job_post_id")->nullable()->after("user_id")->constrained()->nullOnDelete();
            $t->json("plan")->nullable()->after("question_count");
            $t->json("context")->nullable()->after("plan");
            $t->string("engine", 10)->nullable()->after("context");
        });
        Schema::table("interview_turns", function (Blueprint $t) {
            $t->string("kind", 10)->default("main")->after("position");
            $t->unsignedTinyInteger("main_index")->default(0)->after("kind");
            $t->text("say")->nullable()->after("question");
            $t->string("ai_reason", 300)->nullable()->after("answer");
        });
    }
    public function down(): void
    {
        Schema::table("interview_turns", function (Blueprint $t) {
            $t->dropColumn(["kind", "main_index", "say", "ai_reason"]);
        });
        Schema::table("interview_sessions", function (Blueprint $t) {
            $t->dropConstrainedForeignId("job_post_id");
            $t->dropColumn(["plan", "context", "engine"]);
        });
    }
};
