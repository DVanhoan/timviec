package vku.recruitment.ui.interview

import vku.recruitment.ui.components.softCard
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import vku.recruitment.R
import vku.recruitment.data.models.Interview
import vku.recruitment.extension.dateTime
import vku.recruitment.ui.components.Action
import vku.recruitment.ui.components.Screen
import vku.recruitment.ui.navigation.Routes
import vku.recruitment.ui.theme.AppDimens
import vku.recruitment.ui.theme.JobspotColors
import vku.recruitment.utils.UiText
import vku.recruitment.utils.toUiText

/** S-10: lịch sử buổi phỏng vấn, tóm tắt tiến bộ, xóa có xác nhận (US-21–24). */
@Composable
fun InterviewHistoryScreen(vm: InterviewViewModel, onOpen: (Interview) -> Unit, onStart: () -> Unit, onBack: () -> Unit) {
    var error by remember { mutableStateOf<UiText?>(null) }
    var deleting by remember { mutableStateOf<Interview?>(null) }
    var reload by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(reload) {
        error = null
        try {
            vm.loadHistory()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            error = e.toUiText()
        }
    }
    val graded = vm.history?.filter { it.overall != null }.orEmpty()

    Screen(title = stringResource(R.string.interview_history_title), back = onBack) {
        val failure = error
        if (failure != null) {
            Text(failure.asString(), color = JobspotColors.Red)
            Action(stringResource(R.string.action_retry), { reload++ })
            return@Screen
        }
        if (vm.history == null) {
            CircularProgressIndicator()
            return@Screen
        }
        if (graded.isEmpty()) {
            EmptyHistory(onStart)
            return@Screen
        }
        Summary(graded)
        graded.forEach { session -> SessionRow(session, onOpen = { onOpen(session) }, onDelete = { deleting = session }) }
    }

    deleting?.let { session ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text(stringResource(R.string.interview_delete_title)) },
            text = { Text(stringResource(R.string.interview_delete_text, dateTime(session.createdAt))) },
            confirmButton = {
                TextButton({
                    deleting = null
                    scope.launch {
                        try {
                            vm.delete(session.id)
                        } catch (e: CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            error = e.toUiText()
                        }
                    }
                }) { Text(stringResource(R.string.action_delete), color = JobspotColors.Red) }
            },
            dismissButton = { TextButton({ deleting = null }) { Text(stringResource(R.string.interview_delete_keep)) } },
        )
    }
}

@Composable
private fun EmptyHistory(onStart: () -> Unit) {
    val shape = RoundedCornerShape(AppDimens.RadiusLg)
    Column(
        Modifier
            .fillMaxWidth()
            .softCard(shape)
            .padding(AppDimens.SpaceXxl),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.search_gap)),
    ) {
        Text(stringResource(R.string.interview_history_empty), fontWeight = FontWeight.Bold)
        Text(stringResource(R.string.interview_history_empty_hint), color = JobspotColors.Muted)
        Action(stringResource(R.string.interview_start_new), onStart)
    }
}

/** Number of sessions, average and best score, and the change since the previous session. */
@Composable
private fun Summary(graded: List<Interview>) {
    val scores = graded.mapNotNull { it.overall }
    Row(horizontalArrangement = Arrangement.spacedBy(AppDimens.SpaceMd)) {
        Stat(stringResource(R.string.interview_stat_sessions), "${scores.size}", Modifier.weight(1f))
        Stat(stringResource(R.string.interview_stat_average), "${scores.sum() / scores.size}", Modifier.weight(1f))
        Stat(stringResource(R.string.interview_stat_best), "${scores.max()}", Modifier.weight(1f))
    }
    if (scores.size >= 2) {
        val change = scores[0] - scores[1]
        Text(
            when {
                change > 0 -> stringResource(R.string.interview_trend_up, change)
                change < 0 -> stringResource(R.string.interview_trend_down, -change)
                else -> stringResource(R.string.interview_trend_same)
            },
            color = JobspotColors.Muted,
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

@Composable
private fun SessionRow(session: Interview, onOpen: () -> Unit, onDelete: () -> Unit) {
    val shape = RoundedCornerShape(AppDimens.RadiusMd)
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
            .softCard(shape)
            .padding(dimensionResource(R.dimen.search_list_gap)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(session.role, fontWeight = FontWeight.Bold, maxLines = 1)
            Text(
                stringResource(
                    R.string.interview_history_meta,
                    dateTime(session.createdAt),
                    session.answered,
                    session.questionCount,
                    stringResource(if (session.practice) R.string.interview_mode_practice else R.string.interview_mode_real),
                ),
                style = MaterialTheme.typography.bodySmall,
                color = JobspotColors.Muted,
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text("${session.overall}", color = JobspotColors.Primary, style = MaterialTheme.typography.titleLarge)
            Text(
                stringResource(R.string.action_delete),
                color = JobspotColors.Red,
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.clickable(onClick = onDelete).padding(top = AppDimens.SpaceXxs),
            )
        }
    }
}

@Composable
private fun Stat(label: String, value: String, modifier: Modifier) =
    Column(
        modifier
            .background(JobspotColors.LavenderLight, RoundedCornerShape(AppDimens.RadiusMd))
            .padding(AppDimens.SpaceMd),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(value, style = MaterialTheme.typography.titleLarge, color = JobspotColors.OnLavender)
        Text(label, style = MaterialTheme.typography.labelSmall, color = JobspotColors.Muted)
    }
