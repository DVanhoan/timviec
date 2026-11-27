<?php
use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;
return new class extends Migration {
    public function up(): void
    {
        Schema::table("conversations", function (Blueprint $t) {
            $t->timestamp("candidate_hidden_at")->nullable();
            $t->timestamp("employer_hidden_at")->nullable();
        });
        Schema::create("company_photos", function (Blueprint $t) {
            $t->id();
            $t->foreignId("company_id")->constrained()->cascadeOnDelete();
            $t->string("path");
            $t->timestamps();
        });
    }
    public function down(): void
    {
        Schema::dropIfExists("company_photos");
        Schema::table(
            "conversations",
            fn(Blueprint $t) => $t->dropColumn([
                "candidate_hidden_at",
                "employer_hidden_at",
            ]),
        );
    }
};
