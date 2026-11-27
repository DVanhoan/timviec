<?php
namespace App\Services;
/** Validates the AI evaluation (docs/ba/04) and computes the overall score server-side. */
class InterviewScoring
{
    public const WEIGHTS = [
        "relevance" => 25,
        "expertise" => 25,
        "structure" => 20,
        "clarity" => 15,
        "evidence" => 15,
    ];
    /** @param int[] $answeredPositions positions that have a valid answer */
    public static function validate(array $e, array $answeredPositions): array
    {
        $fail = fn(string $why) => throw new \UnexpectedValueException(
            "Invalid evaluation: $why",
        );
        if (!is_string($e["summary"] ?? null) || trim($e["summary"]) === "") {
            $fail("summary");
        }
        $criteria = [];
        foreach ($e["criteria"] ?? [] as $c) {
            $code = $c["code"] ?? null;
            if (!isset(self::WEIGHTS[$code]) || isset($criteria[$code])) {
                $fail("criteria code");
            }
            $s = $c["score"] ?? null;
            if (!is_int($s) || $s < 0 || $s > 10) {
                $fail("criteria score");
            }
            if (!is_string($c["reason"] ?? null) || trim($c["reason"]) === "") {
                $fail("criteria reason");
            }
            $criteria[$code] = ["code" => $code, "score" => $s, "reason" => $c["reason"]];
        }
        if (count($criteria) !== count(self::WEIGHTS)) {
            $fail("criteria count");
        }
        foreach (["strengths", "improvements"] as $k) {
            if (!is_array($e[$k] ?? null)) {
                $fail($k);
            }
            foreach ($e[$k] as $v) {
                if (!is_string($v)) {
                    $fail($k);
                }
            }
        }
        $questions = [];
        foreach ($e["questions"] ?? [] as $q) {
            $i = $q["index"] ?? null;
            $s = $q["score"] ?? null;
            if (!in_array($i, $answeredPositions, true) || isset($questions[$i])) {
                $fail("question index");
            }
            if (!is_int($s) || $s < 0 || $s > 10) {
                $fail("question score");
            }
            $questions[$i] = [
                "index" => $i,
                "score" => $s,
                "feedback" => (string) ($q["feedback"] ?? ""),
                "better_answer_outline" => (string) ($q["better_answer_outline"] ?? ""),
                "strengths" => array_values(array_filter((array) ($q["strengths"] ?? []), "is_string")),
                "improvements" => array_values(array_filter((array) ($q["improvements"] ?? []), "is_string")),
            ];
        }
        if (count($questions) !== count($answeredPositions)) {
            $fail("question coverage");
        }
        $overall = (int) round(
            collect($criteria)->sum(
                fn($c) => ($c["score"] / 10) * self::WEIGHTS[$c["code"]],
            ),
        );
        return [
            "overall_score" => $overall,
            "summary" => $e["summary"],
            "criteria" => array_values($criteria),
            "strengths" => array_values($e["strengths"]),
            "improvements" => array_values($e["improvements"]),
            "questions" => array_values($questions),
        ];
    }
}
