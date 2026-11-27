<?php
use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;
// docs/ba/08-recruitment.md RS-15 / RB-17: employers are told once per (candidate, job).
return new class extends Migration {
    public function up(): void
    {
        Schema::create("talent_alerts", function (Blueprint $t) {
            $t->foreignId("user_id")->constrained()->cascadeOnDelete();
            $t->foreignId("job_post_id")->constrained()->cascadeOnDelete();
            $t->float("score")->nullable();
            $t->timestamp("created_at")->nullable();
            $t->primary(["user_id", "job_post_id"]);
        });
    }
    public function down(): void
    {
        Schema::dropIfExists("talent_alerts");
    }
};
