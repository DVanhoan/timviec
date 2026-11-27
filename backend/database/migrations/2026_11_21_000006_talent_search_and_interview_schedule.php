<?php
use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;
// docs/ba/08-recruitment.md: RS-13 (employers invite discoverable candidates)
// and RS-14 (interview scheduling on an application).
return new class extends Migration {
    public function up(): void
    {
        Schema::create("job_invitations", function (Blueprint $t) {
            $t->id();
            $t->foreignId("job_post_id")->constrained()->cascadeOnDelete();
            $t->foreignId("user_id")->constrained()->cascadeOnDelete();
            $t->foreignId("employer_id")->constrained("users")->cascadeOnDelete();
            $t->text("message")->nullable();
            $t->float("score")->nullable();
            $t->timestamps();
            $t->unique(["job_post_id", "user_id"]); // RB-11
        });
        Schema::table("applications", function (Blueprint $t) {
            $t->dateTime("interview_at")->nullable()->after("status");
            $t->string("interview_mode", 10)->nullable()->after("interview_at");
            $t->string("interview_location", 300)->nullable()->after("interview_mode");
            $t->text("interview_note")->nullable()->after("interview_location");
            $t->string("interview_response", 10)->nullable()->after("interview_note");
            $t->timestamp("interview_responded_at")->nullable()->after("interview_response");
        });
    }
    public function down(): void
    {
        Schema::table("applications", function (Blueprint $t) {
            $t->dropColumn([
                "interview_at",
                "interview_mode",
                "interview_location",
                "interview_note",
                "interview_response",
                "interview_responded_at",
            ]);
        });
        Schema::dropIfExists("job_invitations");
    }
};
