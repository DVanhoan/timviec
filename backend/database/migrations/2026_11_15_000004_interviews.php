<?php
use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;
return new class extends Migration {
    public function up(): void
    {
        Schema::create("interview_sessions", function (Blueprint $t) {
            $t->id();
            $t->foreignId("user_id")->constrained()->cascadeOnDelete();
            $t->string("role", 80);
            $t->string("level", 20);
            $t->string("language", 2);
            $t->string("mode", 10);
            $t->string("status", 20)->default("in_progress");
            $t->unsignedTinyInteger("question_count");
            $t->unsignedTinyInteger("overall_score")->nullable();
            $t->json("evaluation")->nullable();
            $t->text("error")->nullable();
            $t->timestamp("finished_at")->nullable();
            $t->timestamps();
            $t->index(["user_id", "created_at"]);
        });
        Schema::create("interview_turns", function (Blueprint $t) {
            $t->id();
            $t->foreignId("interview_session_id")
                ->constrained()
                ->cascadeOnDelete();
            $t->unsignedTinyInteger("position");
            $t->string("group", 20);
            $t->text("question");
            $t->text("answer")->nullable();
            $t->timestamp("answered_at")->nullable();
            $t->unique(["interview_session_id", "position"]);
        });
    }
    public function down(): void
    {
        Schema::dropIfExists("interview_turns");
        Schema::dropIfExists("interview_sessions");
    }
};
