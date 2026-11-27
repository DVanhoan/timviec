package vku.recruitment.ui.interview

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.res.stringResource
import vku.recruitment.R
import vku.recruitment.data.models.Interview
import vku.recruitment.data.models.Turn

/**
 * Setup choices from S-03, kept until the session is created on the backend.
 * Values are the API codes; the screens show their labels from strings.xml.
 */
object InterviewDraft {
    const val DEFAULT_LEVEL = "Intern"
    const val DEFAULT_COUNT = 5

    var role = ""
    var level = DEFAULT_LEVEL
    var language = Interview.LANGUAGE_VI
    var count = DEFAULT_COUNT
    var practice = true

    /** Set when practising for a specific job post (S-03 then shows the job instead of a role field). */
    var jobId: Long? = null
    var jobTitle = ""

    val mode: String get() = if (practice) Interview.MODE_PRACTICE else Interview.MODE_REAL
}

val InterviewLevels = listOf("Intern", "Fresher", "Junior", "Middle", "Senior")
val InterviewCounts = listOf(3, 5)

@StringRes
fun languageLabel(code: String): Int = if (code == Interview.LANGUAGE_EN) R.string.interview_language_en else R.string.interview_language_vi

/** Vietnamese name of a question group (culture, technical, behavior). */
@Composable
@ReadOnlyComposable
fun groupLabel(code: String): String = when (code) {
    "culture" -> stringResource(R.string.interview_group_culture)
    "technical" -> stringResource(R.string.interview_group_technical)
    "behavior" -> stringResource(R.string.interview_group_behavior)
    else -> code
}

/** Vietnamese name of a grading criterion. */
@Composable
@ReadOnlyComposable
fun criterionLabel(code: String): String = when (code) {
    "relevance" -> stringResource(R.string.interview_criterion_relevance)
    "expertise" -> stringResource(R.string.interview_criterion_expertise)
    "structure" -> stringResource(R.string.interview_criterion_structure)
    "clarity" -> stringResource(R.string.interview_criterion_clarity)
    "evidence" -> stringResource(R.string.interview_criterion_evidence)
    else -> code
}

/** "Câu 2" or "Câu 2 · hỏi nối tiếp", numbered by main question. */
@Composable
@ReadOnlyComposable
fun turnLabel(turn: Turn): String {
    val number = stringResource(R.string.interview_question_number, turn.mainIndex + 1)
    return if (turn.followUp) stringResource(R.string.interview_follow_up_suffix, number) else number
}
