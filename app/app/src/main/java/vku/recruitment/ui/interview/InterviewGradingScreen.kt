package vku.recruitment.ui.interview

import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.stringResource
import kotlinx.coroutines.CancellationException
import vku.recruitment.R
import vku.recruitment.ui.components.Action
import vku.recruitment.ui.theme.JobspotColors
import vku.recruitment.utils.UiText
import vku.recruitment.utils.toUiText

/** S-07: gọi backend chấm điểm; lỗi thì cho thử lại (US-20, BR-11: chỉ chấm lại khi chấm lỗi). */
@Composable
fun InterviewGradingScreen(vm: InterviewViewModel, onDone: () -> Unit, onHome: () -> Unit) {
    var error by remember { mutableStateOf<UiText?>(null) }
    var attempt by remember { mutableIntStateOf(0) }

    LaunchedEffect(attempt) {
        error = null
        try {
            vm.finish()
            onDone()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            error = e.toUiText()
        }
    }

    val failure = error
    RoomStatusCard(
        title = stringResource(if (failure == null) R.string.interview_grading_title else R.string.interview_grading_failed),
        subtitle = stringResource(if (failure == null) R.string.interview_grading_wait else R.string.interview_grading_kept),
        contentAlignment = Alignment.CenterHorizontally,
    ) {
        if (failure == null) {
            CircularProgressIndicator()
        } else {
            Text(failure.asString(), color = JobspotColors.Red)
            Action(stringResource(R.string.action_retry), { attempt++ })
            Action(stringResource(R.string.applied_home), onHome, secondary = true)
        }
    }
}
