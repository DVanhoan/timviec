package vku.recruitment.ui.applications.detail

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel
import vku.recruitment.R
import vku.recruitment.data.models.Application
import vku.recruitment.extension.compactText
import vku.recruitment.extension.dateTime
import vku.recruitment.ui.components.Action
import vku.recruitment.ui.components.ApplicationStatusLabels
import vku.recruitment.ui.components.Chips
import vku.recruitment.ui.components.EmploymentLabels
import vku.recruitment.ui.components.ErrorText
import vku.recruitment.ui.components.InterviewModeLabels
import vku.recruitment.ui.components.InterviewResponseLabels
import vku.recruitment.ui.components.JobHeader
import vku.recruitment.ui.components.LevelLabels
import vku.recruitment.ui.components.Panel
import vku.recruitment.ui.components.Screen
import vku.recruitment.ui.components.Section
import vku.recruitment.ui.components.SettingRow
import vku.recruitment.ui.components.label
import vku.recruitment.ui.navigation.Routes
import vku.recruitment.ui.theme.JobspotColors

@Composable
fun ApplicationDetailScreen(
    id: Long,
    vm: ApplicationDetailViewModel = koinViewModel(),
    onNavigate: (String) -> Unit,
    onBack: () -> Unit,
) {
    val application by vm.application.collectAsStateWithLifecycle()
    val loading by vm.loading.collectAsStateWithLifecycle()
    val error by vm.error.collectAsStateWithLifecycle()

    LaunchedEffect(id) { vm.loadApplication(id) }

    Screen(stringResource(R.string.application_title), onBack) {
        val current = application
        if (current == null) {
            ErrorText(error)
            return@Screen
        }
        current.job?.let { JobHeader(it) }

        Section(stringResource(R.string.application_status))
        Text(label(ApplicationStatusLabels, current.status))
        Text(
            stringResource(
                R.string.application_dates,
                dateTime(current.createdAt.orEmpty()),
                dateTime(current.updatedAt.orEmpty()),
            ),
        )

        if (current.isInterview) {
            InterviewInvitation(
                application = current,
                error = { ErrorText(error) },
                enabled = !loading,
                onRespond = { vm.respondInterview(id, it) },
            )
        }

        Section(stringResource(R.string.application_job_details))
        Chips(listOf(label(LevelLabels, current.job?.level), label(EmploymentLabels, current.job?.employmentType)))

        Section(stringResource(R.string.application_details))
        SettingRow(current.resume?.filename.orEmpty(), icon = Icons.Outlined.Description) {
            onNavigate(Routes.resume(current.resumeId))
        }
        Text(current.coverLetter.orEmpty())

        Section(stringResource(R.string.application_ai_match))
        Text(stringResource(R.string.score_out_of_100, current.analysis?.score?.compactText().orEmpty()))
        Action(stringResource(R.string.application_apply_more), { onNavigate(Routes.SEARCH) })
    }
}

/** Interview time and place, with buttons to accept or decline (RS-06). */
@Composable
private fun InterviewInvitation(
    application: Application,
    error: @Composable () -> Unit,
    enabled: Boolean,
    onRespond: (String) -> Unit,
) {
    val response = application.interviewResponse ?: Application.RESPONSE_PENDING
    Section(stringResource(R.string.application_interview_schedule))
    Panel {
        Text(dateTime(application.interviewAt.orEmpty()), style = MaterialTheme.typography.titleMedium)
        Text(
            stringResource(
                R.string.application_interview_place,
                label(InterviewModeLabels, application.interviewMode),
                application.interviewLocation.orEmpty(),
            ),
        )
        application.interviewNote?.takeIf { it.isNotBlank() }?.let { Text(it, color = JobspotColors.Muted) }
        Text(
            label(InterviewResponseLabels, response),
            color = if (response == Application.RESPONSE_ACCEPTED) JobspotColors.Green else JobspotColors.Orange,
        )
    }
    error()
    if (response != Application.RESPONSE_ACCEPTED) {
        Action(stringResource(R.string.application_accept), { onRespond(Application.RESPONSE_ACCEPTED) }, enabled = enabled)
    }
    if (response != Application.RESPONSE_DECLINED) {
        Action(
            stringResource(R.string.application_decline),
            { onRespond(Application.RESPONSE_DECLINED) },
            secondary = true,
            enabled = enabled,
        )
    }
}
