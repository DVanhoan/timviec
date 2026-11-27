package vku.recruitment.ui.job.apply

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel
import vku.recruitment.R
import vku.recruitment.data.models.Resume
import vku.recruitment.ui.components.Action
import vku.recruitment.ui.components.ErrorText
import vku.recruitment.ui.components.Field
import vku.recruitment.ui.components.JobHeader
import vku.recruitment.ui.components.Panel
import vku.recruitment.ui.components.Screen
import vku.recruitment.ui.components.Section
import vku.recruitment.data.models.Interview
import vku.recruitment.ui.navigation.Routes
import vku.recruitment.ui.theme.AppDimens
import vku.recruitment.utils.Constants

private const val COVER_LETTER_LINES = 4
private const val MAX_INTERVIEWS_SHOWN = 5

@Composable
fun ApplyScreen(
    id: Long,
    vm: ApplyViewModel = koinViewModel(),
    onNavigate: (String) -> Unit,
    onBack: () -> Unit,
) {
    var letter by rememberSaveable { mutableStateOf("") }
    val state by vm.uiState.collectAsStateWithLifecycle()
    val loading by vm.loading.collectAsStateWithLifecycle()
    val error by vm.error.collectAsStateWithLifecycle()

    val upload = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) vm.uploadResume(uri) {}
    }

    LaunchedEffect(id) { vm.loadData(id) }

    Screen(stringResource(R.string.apply_title), onBack) {
        val job = state.job
        if (job == null) {
            ErrorText(error)
            if (error == null) {
                Box(Modifier.fillMaxWidth().padding(AppDimens.SpaceXxxl), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            return@Screen
        }

        JobHeader(job)
        Section(stringResource(R.string.apply_choose_cv))
        if (state.resumes.isEmpty()) {
            Text(stringResource(R.string.apply_no_cv), style = MaterialTheme.typography.bodyMedium)
        }
        state.resumes.forEach { cv ->
            ResumeOption(cv, selected = state.selectedResumeId == cv.id) { vm.selectResume(cv.id) }
        }
        Action(
            stringResource(R.string.apply_upload_other),
            { upload.launch(Constants.Upload.RESUME_MIME_TYPES) },
            secondary = true,
        )

        Field(
            stringResource(R.string.apply_cover_letter),
            letter,
            { letter = it },
            stringResource(R.string.apply_cover_letter_hint),
            lines = COVER_LETTER_LINES,
        )

        if (state.interviews.isNotEmpty()) {
            Section(stringResource(R.string.apply_attach_interview))
            Text(stringResource(R.string.apply_attach_interview_hint), style = MaterialTheme.typography.bodySmall)
            state.interviews.take(MAX_INTERVIEWS_SHOWN).forEach { session ->
                InterviewOption(session, forThisJob = session.jobId == id, selected = state.attachedInterviewId == session.id) {
                    vm.toggleInterview(session.id)
                }
            }
        }

        ErrorText(error)
        Action(
            stringResource(R.string.job_apply_now_short),
            { vm.apply(id, letter) { onNavigate(Routes.applied(id)) } },
            enabled = state.selectedResumeId > 0 && !loading,
        )
    }
}

@Composable
private fun ResumeOption(cv: Resume, selected: Boolean, onSelect: () -> Unit) {
    Panel(
        onClick = if (cv.isReady) onSelect else null,
        tint = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
    ) {
        Text(cv.filename, style = MaterialTheme.typography.labelLarge)
        Text(
            stringResource(if (cv.isReady) R.string.apply_cv_ready else R.string.apply_cv_processing),
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

@Composable
private fun InterviewOption(session: Interview, forThisJob: Boolean, selected: Boolean, onToggle: () -> Unit) {
    Panel(
        onClick = onToggle,
        tint = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
    ) {
        Text(
            stringResource(R.string.apply_interview_score, session.overall?.toString() ?: "—", session.label.orEmpty()),
            style = MaterialTheme.typography.labelLarge,
        )
        val roleLevel = stringResource(R.string.job_info_pair, session.role, session.level)
        Text(
            if (forThisJob) stringResource(R.string.apply_interview_for_job, roleLevel) else roleLevel,
            style = MaterialTheme.typography.bodySmall,
        )
    }
}
