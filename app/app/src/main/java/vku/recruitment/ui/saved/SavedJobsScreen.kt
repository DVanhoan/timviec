package vku.recruitment.ui.saved

import vku.recruitment.ui.navigation.Routes

import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel
import vku.recruitment.R
import vku.recruitment.data.models.Job
import vku.recruitment.ui.components.Action
import vku.recruitment.ui.components.ConfirmSheet
import vku.recruitment.ui.components.Empty
import vku.recruitment.ui.components.ErrorText
import vku.recruitment.ui.components.JobCard
import vku.recruitment.ui.components.Screen
import vku.recruitment.ui.components.Sheet
import vku.recruitment.ui.theme.JobspotColors

@Composable
fun SavedJobsScreen(
    vm: SavedJobsViewModel = koinViewModel(),
    onNavigate: (String) -> Unit,
    onBack: (() -> Unit)? = null,
    bottomBar: @Composable () -> Unit = {},
) {
    val savedJobs by vm.savedJobs.collectAsStateWithLifecycle()
    val loading by vm.loading.collectAsStateWithLifecycle()
    val error by vm.error.collectAsStateWithLifecycle()

    var optionsFor by remember { mutableStateOf<Job?>(null) }
    var confirmClear by remember { mutableStateOf(false) }

    Screen(
        title = stringResource(R.string.saved_title),
        back = onBack,
        actions = {
            TextButton(onClick = { confirmClear = true }) {
                Text(
                    text = stringResource(R.string.saved_clear_all),
                    color = JobspotColors.Orange,
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        },
        bottom = bottomBar,
    ) {
        ErrorText(error)

        if (savedJobs.isEmpty() && !loading) {
            Empty(
                title = stringResource(R.string.saved_empty_title),
                subtitle = stringResource(R.string.saved_empty_subtitle),
                art = R.drawable.empty_saved_art,
                action = stringResource(R.string.saved_find_jobs),
            ) { onNavigate(Routes.SEARCH) }
        }

        savedJobs.forEach { job ->
            Box {
                JobCard(job, onNavigate)
                IconButton(
                    onClick = { optionsFor = job },
                    modifier = Modifier.align(Alignment.TopEnd),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.MoreVert,
                        contentDescription = stringResource(R.string.action_options),
                        tint = JobspotColors.Subtle,
                    )
                }
            }
        }
    }

    if (confirmClear) {
        ConfirmSheet(
            title = stringResource(R.string.saved_clear_title),
            description = stringResource(R.string.saved_clear_description),
            dismiss = { confirmClear = false },
            confirm = { vm.clearAll { confirmClear = false } },
            button = stringResource(R.string.saved_clear_all),
        )
    }

    optionsFor?.let { job ->
        SavedJobOptions(
            dismiss = { optionsFor = null },
            onMessage = {
                vm.messageCompany(job) { chatId ->
                    optionsFor = null
                    onNavigate(Routes.chat(chatId))
                }
            },
            onShare = {
                optionsFor = null
                onNavigate(Routes.newPost(job.id))
            },
            onRemove = {
                optionsFor = null
                vm.remove(job.id)
            },
            onApply = {
                optionsFor = null
                onNavigate(Routes.apply(job.id))
            },
        )
    }
}

@Composable
private fun SavedJobOptions(
    dismiss: () -> Unit,
    onMessage: () -> Unit,
    onShare: () -> Unit,
    onRemove: () -> Unit,
    onApply: () -> Unit,
) {
    Sheet(title = stringResource(R.string.options_title), dismiss = dismiss) {
        Action(stringResource(R.string.saved_action_message), onMessage, secondary = true)
        Action(stringResource(R.string.saved_action_share), onShare, secondary = true)
        Action(stringResource(R.string.saved_action_remove), onRemove, secondary = true)
        Action(stringResource(R.string.saved_action_apply), onApply)
    }
}
