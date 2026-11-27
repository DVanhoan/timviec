package vku.recruitment.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.res.stringResource
import vku.recruitment.R

// Labels for values that the API stores and filters by. Keys stay as the backend sends
// them; the Vietnamese text lives in strings.xml. Maps keep their order for pickers.

val CategoryLabels: Map<String, Int> =
    linkedMapOf(
        "Design" to R.string.category_design,
        "Finance" to R.string.category_finance,
        "Education" to R.string.category_education,
        "Restaurant" to R.string.category_restaurant,
        "Health" to R.string.category_health,
        "Technology" to R.string.category_technology,
        "Programmer" to R.string.category_programmer,
        "Marketing" to R.string.category_marketing,
        "Other" to R.string.category_other,
    )

val LevelLabels: Map<String, Int> =
    linkedMapOf(
        "Junior" to R.string.level_junior,
        "Senior" to R.string.level_senior,
        "Leader" to R.string.level_leader,
        "Manager" to R.string.level_manager,
    )

val EmploymentLabels: Map<String, Int> =
    linkedMapOf(
        "full_time" to R.string.employment_full_time,
        "part_time" to R.string.employment_part_time,
        "contract" to R.string.employment_contract,
        "temporary" to R.string.employment_temporary,
        "apprenticeship" to R.string.employment_apprenticeship,
        "internship" to R.string.employment_internship,
        "volunteer" to R.string.employment_volunteer,
    )

/** Employment types a candidate can look for (volunteer is shown but not searched for). */
val SearchableEmploymentLabels: Map<String, Int> = EmploymentLabels.filterKeys { it != "volunteer" }

val WorkplaceLabels: Map<String, Int> =
    linkedMapOf(
        "on_site" to R.string.workplace_on_site,
        "hybrid" to R.string.workplace_hybrid,
        "remote" to R.string.workplace_remote,
    )

val ApplicationStatusLabels: Map<String, Int> =
    mapOf(
        "submitted" to R.string.application_status_submitted,
        "reviewing" to R.string.application_status_reviewing,
        "shortlisted" to R.string.application_status_shortlisted,
        "interview" to R.string.application_status_interview,
        "rejected" to R.string.application_status_rejected,
        "hired" to R.string.application_status_hired,
    )

val InterviewModeLabels: Map<String, Int> =
    mapOf("online" to R.string.interview_mode_online, "onsite" to R.string.interview_mode_onsite)

val InterviewResponseLabels: Map<String, Int> =
    mapOf(
        "pending" to R.string.interview_response_pending,
        "accepted" to R.string.interview_response_accepted,
        "declined" to R.string.interview_response_declined,
    )

val ResumeStatusLabels: Map<String, Int> =
    mapOf(
        "pending" to R.string.resume_status_pending,
        "processing" to R.string.resume_status_processing,
        "ready" to R.string.resume_status_ready,
        "failed" to R.string.resume_status_failed,
    )

val GenderLabels: Map<String, Int> =
    linkedMapOf(
        "male" to R.string.gender_male,
        "female" to R.string.gender_female,
        "other" to R.string.gender_other,
        "undisclosed" to R.string.gender_undisclosed,
    )

val MatchParts: Map<String, Int> =
    mapOf(
        "skills" to R.string.match_part_skills,
        "soft_skills" to R.string.match_part_soft_skills,
        "experience" to R.string.match_part_experience,
        "lexical" to R.string.match_part_lexical,
        "semantic" to R.string.match_part_semantic,
    )

/** Label for an API value, or the raw value when it has no translation. */
@Composable
@ReadOnlyComposable
fun label(labels: Map<String, Int>, key: String?): String {
    val value = key.orEmpty()
    return labels[value]?.let { stringResource(it) } ?: value
}

/** Resolves a label map to text, for pickers and toggles that show every option. */
@Composable
@ReadOnlyComposable
fun Map<String, Int>.resolved(): Map<String, String> {
    val result = LinkedHashMap<String, String>(size)
    forEach { (key, id) -> result[key] = stringResource(id) }
    return result
}
