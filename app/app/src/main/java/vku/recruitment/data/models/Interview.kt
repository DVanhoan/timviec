package vku.recruitment.data.models

import com.google.gson.annotations.SerializedName

/**
 * A practice interview session (`/interviews`). The list endpoint returns the summary
 * fields only; [turns], [evaluation] and the plan come with a single session.
 */
data class Interview(
    @SerializedName("id") val id: Long = 0,
    @SerializedName("role") val role: String = "",
    @SerializedName("level") val level: String = "",
    /** "vi" or "en". */
    @SerializedName("language") val language: String = LANGUAGE_VI,
    /** "practice" or "real". */
    @SerializedName("mode") val mode: String = MODE_PRACTICE,
    @SerializedName("status") val status: String = "",
    @SerializedName("question_count") val questionCount: Int = 0,
    /** Main questions answered; follow-ups count with their main question. */
    @SerializedName("answered") val answered: Int = 0,
    @SerializedName("overall_score") val overall: Int? = null,
    @SerializedName("label") val label: String? = null,
    @SerializedName("job") val job: InterviewJob? = null,
    @SerializedName("created_at") val createdAt: String = "",
    @SerializedName("turns") val turns: List<Turn> = emptyList(),
    /** Question groups of the plan, so the roadmap shows progress without the later questions. */
    @SerializedName("plan_groups") val planGroups: List<String> = emptyList(),
    @SerializedName("skills") val skills: SkillGap? = null,
    /** The interviewer has nothing more to ask. */
    @SerializedName("done") val done: Boolean = false,
    @SerializedName("evaluation") val evaluation: Evaluation? = null,
    @SerializedName("error") val error: String? = null,
) {
    /** The question the candidate has to answer now, if the interviewer is waiting for one. */
    val pending: Turn? get() = turns.firstOrNull { it.answer == null }
    val practice: Boolean get() = mode == MODE_PRACTICE
    val jobId: Long? get() = job?.id?.takeIf { it > 0 }
    val missingSkills: List<String> get() = skills?.missing.orEmpty()
    val summary: String get() = evaluation?.summary.orEmpty()
    val criteria: List<CriterionScore> get() = evaluation?.criteria.orEmpty()
    val strengths: List<String> get() = evaluation?.strengths.orEmpty()
    val improvements: List<String> get() = evaluation?.improvements.orEmpty()
    val questions: List<QuestionEval> get() = evaluation?.questions.orEmpty()

    companion object {
        const val STATUS_EVALUATED = "evaluated"
        const val STATUS_INSUFFICIENT = "insufficient_data"
        const val MODE_PRACTICE = "practice"
        const val MODE_REAL = "real"
        const val LANGUAGE_VI = "vi"
        const val LANGUAGE_EN = "en"
    }
}

/** The job a session was practised for. */
data class InterviewJob(
    @SerializedName("id") val id: Long = 0,
    @SerializedName("title") val title: String? = null,
    @SerializedName("company") val company: String? = null,
)

data class SkillGap(
    @SerializedName("matched") val matched: List<String> = emptyList(),
    @SerializedName("missing") val missing: List<String> = emptyList(),
)

/** One question asked by the AI interviewer, and the candidate's answer. */
data class Turn(
    @SerializedName("position") val position: Int = 0,
    /** "main" or "follow_up". */
    @SerializedName("kind") val kind: String = KIND_MAIN,
    @SerializedName("main_index") val mainIndex: Int = 0,
    @SerializedName("group") val group: String = "",
    @SerializedName("question") val question: String = "",
    /** What the interviewer says: an acknowledgement, then the question. */
    @SerializedName("say") val say: String? = null,
    @SerializedName("answer") val answer: String? = null,
) {
    val followUp: Boolean get() = kind == KIND_FOLLOW_UP

    /** The interviewer's short acknowledgement spoken before the question, if any. */
    val ack: String?
        get() {
            val spoken = say ?: return null
            return spoken.removeSuffix(question).trim().takeIf { it.isNotBlank() && it != spoken.trim() }
        }

    companion object {
        const val KIND_MAIN = "main"
        const val KIND_FOLLOW_UP = "follow_up"
    }
}

data class Evaluation(
    @SerializedName("summary") val summary: String? = null,
    @SerializedName("criteria") val criteria: List<CriterionScore> = emptyList(),
    @SerializedName("strengths") val strengths: List<String> = emptyList(),
    @SerializedName("improvements") val improvements: List<String> = emptyList(),
    @SerializedName("questions") val questions: List<QuestionEval> = emptyList(),
)

data class CriterionScore(
    @SerializedName("code") val code: String = "",
    /** 0–10. */
    @SerializedName("score") val score: Int = 0,
    @SerializedName("reason") val reason: String? = null,
)

data class QuestionEval(
    /** The [Turn.position] it belongs to. */
    @SerializedName("index") val index: Int = 0,
    @SerializedName("score") val score: Int = 0,
    @SerializedName("feedback") val feedback: String? = null,
    @SerializedName("better_answer_outline") val better: String? = null,
    @SerializedName("strengths") val strengths: List<String> = emptyList(),
    @SerializedName("improvements") val improvements: List<String> = emptyList(),
)

/** Body of `POST /interviews`. [role] is ignored by the server when [jobId] is set. */
data class CreateInterviewRequest(
    @SerializedName("role") val role: String?,
    @SerializedName("job_post_id") val jobId: Long?,
    @SerializedName("level") val level: String,
    @SerializedName("language") val language: String,
    @SerializedName("mode") val mode: String,
    @SerializedName("question_count") val questionCount: Int,
)

/** Body of `POST /interviews/{id}/answers`. */
data class AnswerRequest(
    @SerializedName("position") val position: Int,
    @SerializedName("answer") val answer: String,
)
