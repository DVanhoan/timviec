package vku.recruitment.ui.profile.resumes

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import org.koin.androidx.compose.koinViewModel
import vku.recruitment.R
import vku.recruitment.data.models.Resume
import vku.recruitment.ui.components.Action
import vku.recruitment.ui.components.ErrorText
import vku.recruitment.ui.components.Panel
import vku.recruitment.ui.components.ResumeStatusLabels
import vku.recruitment.ui.components.Screen
import vku.recruitment.ui.components.label
import vku.recruitment.ui.navigation.Routes
import vku.recruitment.utils.Constants

/** How often the list refreshes while a CV is still being analysed. */
private const val POLL_INTERVAL_MS = 4_000L

@Composable
fun ResumesScreen(
    vm: ResumesViewModel = koinViewModel(),
    onNavigate: (String) -> Unit,
    onBack: () -> Unit,
) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val error by vm.error.collectAsStateWithLifecycle()

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) vm.upload(uri)
    }

    LaunchedEffect(Unit) { vm.loadResumes() }
    LaunchedEffect(state.resumes) {
        if (state.hasPending) {
            delay(POLL_INTERVAL_MS)
            vm.loadResumes(quiet = true)
        }
    }

    Screen(stringResource(R.string.resumes_title), onBack) {
        Action(stringResource(R.string.resumes_upload), { picker.launch(Constants.Upload.RESUME_MIME_TYPES) }, secondary = true)
        Text(stringResource(R.string.resumes_upload_hint), style = MaterialTheme.typography.bodySmall)
        ErrorText(error)

        state.resumes?.let { resumes ->
            resumes.forEach { cv ->
                ResumeCard(
                    cv = cv,
                    inUse = state.selectedResumeId == cv.id,
                    onOpen = { onNavigate(Routes.resume(cv.id)) },
                    onSelect = { vm.select(cv.id) },
                )
            }
            TextButton(onClick = { vm.loadResumes() }) { Text(stringResource(R.string.action_refresh)) }
        }
    }
}

@Composable
private fun ResumeCard(cv: Resume, inUse: Boolean, onOpen: () -> Unit, onSelect: () -> Unit) {
    Panel(onClick = onOpen, tint = MaterialTheme.colorScheme.secondary) {
        Text(cv.filename, style = MaterialTheme.typography.labelLarge)
        Text(label(ResumeStatusLabels, cv.status), style = MaterialTheme.typography.bodyMedium)
        cv.error?.takeIf { it.isNotBlank() }?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        if (cv.isReady) {
            TextButton(onClick = onSelect) {
                Text(stringResource(if (inUse) R.string.resumes_in_use else R.string.resumes_use_this))
            }
        }
    }
}
