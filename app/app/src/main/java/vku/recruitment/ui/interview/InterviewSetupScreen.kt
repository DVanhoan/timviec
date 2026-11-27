package vku.recruitment.ui.interview

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import vku.recruitment.R
import vku.recruitment.data.models.Interview
import vku.recruitment.ui.components.Action
import vku.recruitment.ui.components.Chips
import vku.recruitment.ui.components.Field
import vku.recruitment.ui.components.Screen
import vku.recruitment.ui.theme.AppDimens
import vku.recruitment.ui.theme.JobspotColors

private const val MIN_ROLE_LENGTH = 2

/**
 * S-03: thiết lập buổi. Vị trí nhập tự do (BR-09), bắt buộc không trống,
 * trừ khi luyện cho một tin tuyển dụng cụ thể ([jobId] > 0): khi đó AI hỏi theo tin đó và CV.
 */
@Composable
fun InterviewSetupScreen(jobId: Long = 0, onContinue: () -> Unit, onBack: () -> Unit) {
    val forJob = jobId > 0
    LaunchedEffect(jobId) { if (!forJob) InterviewDraft.jobId = null }

    // Chips show text, so map the labels back to API codes when saving.
    val languageOptions = listOf(Interview.LANGUAGE_VI, Interview.LANGUAGE_EN).associateBy { stringResource(languageLabel(it)) }
    val countOptions = InterviewCounts.associateBy { stringResource(R.string.interview_count_option, it) }
    val practiceLabel = stringResource(R.string.interview_mode_practice)
    val realLabel = stringResource(R.string.interview_mode_real)

    var role by remember { mutableStateOf("") }
    var level by remember { mutableStateOf(InterviewDraft.level) }
    var language by remember { mutableStateOf(languageOptions.entries.first { it.value == InterviewDraft.language }.key) }
    var count by remember { mutableStateOf(countOptions.entries.firstOrNull { it.value == InterviewDraft.count }?.key ?: countOptions.keys.last()) }
    var mode by remember { mutableStateOf(if (InterviewDraft.practice) practiceLabel else realLabel) }
    var touched by remember { mutableStateOf(false) }
    val valid = forJob || role.trim().length >= MIN_ROLE_LENGTH

    Screen(
        title = stringResource(R.string.interview_setup_title),
        back = onBack,
        bottom = {
            Column(Modifier.padding(AppDimens.SpaceLg)) {
                Action(stringResource(R.string.interview_continue), {
                    touched = true
                    if (valid) {
                        InterviewDraft.jobId = jobId.takeIf { forJob }
                        InterviewDraft.role = if (forJob) InterviewDraft.jobTitle else role.trim()
                        InterviewDraft.level = level
                        InterviewDraft.language = languageOptions.getValue(language)
                        InterviewDraft.count = countOptions.getValue(count)
                        InterviewDraft.practice = mode == practiceLabel
                        onContinue()
                    }
                })
            }
        },
    ) {
        if (forJob) {
            SetupSection(stringResource(R.string.interview_for_job)) {
                Text(InterviewDraft.jobTitle, style = MaterialTheme.typography.titleMedium)
                Text(stringResource(R.string.interview_for_job_hint), color = JobspotColors.Muted, style = MaterialTheme.typography.bodySmall)
            }
        } else {
            Field(
                stringResource(R.string.interview_role),
                role,
                { role = it },
                stringResource(R.string.interview_role_hint),
            )
            if (touched && !valid) {
                Text(stringResource(R.string.interview_role_required), color = JobspotColors.Red, style = MaterialTheme.typography.bodySmall)
            }
            Chips(stringArrayResource(R.array.interview_role_suggestions).toList(), role) { role = it }
        }

        SetupSection(stringResource(R.string.interview_level)) { Chips(InterviewLevels, level) { level = it } }
        SetupSection(stringResource(R.string.interview_language)) { Chips(languageOptions.keys.toList(), language) { language = it } }
        SetupSection(stringResource(R.string.interview_count)) { Chips(countOptions.keys.toList(), count) { count = it } }
        SetupSection(stringResource(R.string.interview_mode)) {
            Chips(listOf(practiceLabel, realLabel), mode) { mode = it }
            Text(
                stringResource(if (mode == practiceLabel) R.string.interview_mode_practice_hint else R.string.interview_mode_real_hint),
                color = JobspotColors.Muted,
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
private fun SetupSection(title: String, content: @Composable ColumnScope.() -> Unit) =
    Column(verticalArrangement = Arrangement.spacedBy(AppDimens.SpaceSm)) {
        Text(title, fontWeight = FontWeight.Bold)
        content()
    }
