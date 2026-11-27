package vku.recruitment.ui.interview

import androidx.annotation.StringRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import vku.recruitment.R
import vku.recruitment.ui.components.Action
import vku.recruitment.ui.theme.JobspotColors
import vku.recruitment.utils.UiText
import vku.recruitment.utils.toUiText

private const val STEP_COUNT = 3
private const val PERCENT = 100
private const val PROGRESS_ANIMATION_MS = 600
private const val ROOM_READY_DELAY_MS = 500L
private const val JOINED_DELAY_MS = 400L

private data class PrepareStep(@StringRes val title: Int, @StringRes val done: Int)

private val steps = listOf(
    PrepareStep(R.string.interview_prepare_room, R.string.interview_prepare_room_done),
    PrepareStep(R.string.interview_prepare_questions, R.string.interview_prepare_questions_done),
    PrepareStep(R.string.interview_prepare_join, R.string.interview_prepare_join_done),
)

/** S-04b: tạo buổi thật trên backend (AI sinh câu hỏi), có lỗi và thử lại. */
@Composable
fun InterviewPrepareScreen(vm: InterviewViewModel, onReady: () -> Unit, onBack: () -> Unit) {
    var step by remember { mutableIntStateOf(0) }
    var error by remember { mutableStateOf<UiText?>(null) }
    var attempt by remember { mutableIntStateOf(0) }

    LaunchedEffect(attempt) {
        error = null
        step = 0
        delay(ROOM_READY_DELAY_MS)
        step = 1
        try {
            vm.create()
            step = 2
            delay(ROOM_READY_DELAY_MS)
            step = 3
            delay(JOINED_DELAY_MS)
            onReady()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            error = e.toUiText()
        }
    }
    val progress by animateFloatAsState(step / STEP_COUNT.toFloat(), tween(PROGRESS_ANIMATION_MS), label = "progress")

    val failure = error
    RoomStatusCard(
        title = stringResource(if (failure == null) R.string.interview_prepare_title else R.string.interview_prepare_failed),
        subtitle = stringResource(if (failure == null) R.string.interview_prepare_wait else R.string.interview_prepare_retry_hint),
    ) {
        if (failure != null) {
            Text(failure.asString(), color = JobspotColors.Red)
            Action(stringResource(R.string.action_retry), { attempt++ })
            Action(stringResource(R.string.action_back), onBack, secondary = true)
            return@RoomStatusCard
        }
        steps.forEachIndexed { index, item ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        stringResource(item.title),
                        fontWeight = FontWeight.Bold,
                        color = if (index <= step) MaterialTheme.colorScheme.onSurface else JobspotColors.Subtle,
                    )
                    Text(
                        stringResource(
                            when {
                                index < step -> item.done
                                index == step -> R.string.interview_step_working
                                else -> R.string.interview_step_waiting
                            },
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = if (index < step) JobspotColors.Green else JobspotColors.Subtle,
                    )
                }
                if (index < step) {
                    Text(stringResource(R.string.interview_step_check), color = JobspotColors.Green, fontWeight = FontWeight.Bold)
                } else if (index == step) {
                    CircularProgressIndicator(
                        Modifier.size(dimensionResource(R.dimen.interview_step_spinner)),
                        strokeWidth = dimensionResource(R.dimen.profile_avatar_border),
                    )
                }
            }
        }
        Row {
            Spacer(Modifier.weight(1f))
            Text(
                stringResource(R.string.interview_progress_percent, (progress * PERCENT).toInt()),
                color = JobspotColors.Primary,
                fontWeight = FontWeight.Bold,
            )
        }
        LinearProgressIndicator(progress = { progress }, Modifier.fillMaxWidth())
    }
}
