@file:OptIn(ExperimentalMaterial3Api::class)

package vku.recruitment.ui.interview

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import vku.recruitment.R
import vku.recruitment.data.models.Interview
import vku.recruitment.data.models.Turn
import vku.recruitment.ui.theme.AppDimens
import vku.recruitment.ui.theme.JobspotColors
import vku.recruitment.ui.theme.LocalInterviewRoomColors
import vku.recruitment.utils.UiText
import vku.recruitment.utils.toUiText

private const val TICK_MS = 1_000L
private const val SECONDS_PER_MINUTE = 60
private const val MAX_MISSING_SKILLS = 6
private const val ON_DARK_SECONDARY_ALPHA = 0.8f
private const val ON_DARK_ACK_ALPHA = 0.7f
private const val ON_DARK_HINT_ALPHA = 0.5f
private const val ON_DARK_BORDER_ALPHA = 0.3f
private const val DISABLED_ALPHA = 0.5f

private enum class Drawer { Hint, Roadmap }

private fun mmss(seconds: Int) = "%02d:%02d".format(seconds / SECONDS_PER_MINUTE, seconds % SECONDS_PER_MINUTE)

/**
 * S-05: phòng phỏng vấn (nền tối). AI hỏi theo từng lượt: sau mỗi câu trả lời, server quyết định
 * hỏi nối tiếp, sang câu chính kế tiếp, hoặc kết thúc. Trả lời bằng chữ; giọng nói nối ở giai đoạn 2.
 */
@Composable
fun InterviewRoomScreen(vm: InterviewViewModel, onFinish: () -> Unit, onExit: () -> Unit) {
    val session = vm.current ?: run { LaunchedEffect(Unit) { onExit() }; return }
    val question = session.pending ?: run { LaunchedEffect(Unit) { onFinish() }; return }
    val room = LocalInterviewRoomColors.current
    val onRoom = JobspotColors.OnPrimary

    var totalSeconds by remember { mutableIntStateOf(0) }
    var questionSeconds by remember { mutableIntStateOf(0) }
    var text by remember { mutableStateOf("") }
    var sending by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<UiText?>(null) }
    var drawer by remember { mutableStateOf<Drawer?>(null) }
    var confirmExit by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(question.position) { questionSeconds = 0 }
    LaunchedEffect(Unit) {
        while (true) {
            delay(TICK_MS)
            totalSeconds++
            questionSeconds++
        }
    }

    val submit: () -> Unit = {
        sending = true
        scope.launch {
            try {
                vm.answer(question.position, text)
                text = ""
                // The next turn (follow-up or next main question) arrives with the response.
                if (vm.current?.pending == null) onFinish()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                error = e.toUiText()
            } finally {
                sending = false
            }
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(room.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .padding(AppDimens.SpaceLg),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Pill(stringResource(R.string.job_info_pair, session.role, session.level), Modifier.weight(1f))
            Spacer(Modifier.width(AppDimens.SpaceSm))
            Pill(stringResource(R.string.interview_timer, mmss(totalSeconds)))
        }
        Spacer(Modifier.height(AppDimens.SpaceMd))
        QuestionCard(session, question, mmss(questionSeconds), Modifier.weight(1f))
        Spacer(Modifier.height(dimensionResource(R.dimen.search_gap)))
        OutlinedTextField(
            value = text,
            onValueChange = {
                text = it
                error = null
            },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = dimensionResource(R.dimen.interview_answer_min), max = dimensionResource(R.dimen.interview_answer_max)),
            placeholder = { Text(stringResource(R.string.interview_answer_hint), color = onRoom.copy(alpha = ON_DARK_HINT_ALPHA)) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = onRoom,
                unfocusedTextColor = onRoom,
                focusedBorderColor = JobspotColors.Lilac,
                unfocusedBorderColor = onRoom.copy(alpha = ON_DARK_BORDER_ALPHA),
                cursorColor = onRoom,
            ),
        )
        error?.let {
            Text(
                it.asString(),
                color = JobspotColors.Red,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = AppDimens.SpaceXs),
            )
        }
        Spacer(Modifier.height(dimensionResource(R.dimen.search_gap)))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppDimens.SpaceSm)) {
            if (session.practice) RoomChip(stringResource(R.string.interview_hint), Modifier.weight(1f)) { drawer = Drawer.Hint }
            RoomChip(
                stringResource(R.string.interview_roadmap_progress, question.mainIndex + 1, session.questionCount),
                Modifier.weight(1f),
            ) { drawer = Drawer.Roadmap }
        }
        Spacer(Modifier.height(dimensionResource(R.dimen.search_gap)))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.search_gap))) {
            Button(
                onClick = { confirmExit = true },
                colors = ButtonDefaults.buttonColors(containerColor = room.exit, contentColor = JobspotColors.Red),
                shape = CircleShape,
                contentPadding = PaddingValues(),
                modifier = Modifier.size(AppDimens.ButtonHeight),
            ) { Text(stringResource(R.string.interview_exit_mark), color = JobspotColors.Red) }
            Button(
                enabled = !sending,
                onClick = submit,
                colors = ButtonDefaults.buttonColors(
                    containerColor = room.accent,
                    contentColor = onRoom,
                    disabledContainerColor = room.accent.copy(alpha = DISABLED_ALPHA),
                ),
                shape = RoundedCornerShape(AppDimens.RadiusPill),
                modifier = Modifier.weight(1f).height(AppDimens.ButtonHeight),
            ) {
                Text(
                    stringResource(if (sending) R.string.interview_thinking else R.string.interview_submit),
                    color = onRoom,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }

    drawer?.let { which ->
        ModalBottomSheet(onDismissRequest = { drawer = null }, containerColor = MaterialTheme.colorScheme.surface) {
            Column(
                Modifier.padding(horizontal = AppDimens.SpaceXl).padding(bottom = dimensionResource(R.dimen.interview_sheet_bottom)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.search_gap)),
            ) {
                when (which) {
                    Drawer.Hint -> HintContent(session)
                    Drawer.Roadmap -> RoadmapContent(session, question)
                }
            }
        }
    }
    if (confirmExit) {
        AlertDialog(
            onDismissRequest = { confirmExit = false },
            title = { Text(stringResource(R.string.interview_exit_title)) },
            text = { Text(stringResource(R.string.interview_exit_text)) },
            confirmButton = {
                TextButton({
                    confirmExit = false
                    onFinish()
                }) { Text(stringResource(R.string.interview_exit_grade)) }
            },
            dismissButton = { TextButton({ confirmExit = false }) { Text(stringResource(R.string.interview_exit_stay)) } },
        )
    }
}

@Composable
private fun QuestionCard(session: Interview, question: Turn, timer: String, modifier: Modifier) {
    val onRoom = JobspotColors.OnPrimary
    Column(
        modifier
            .fillMaxWidth()
            .background(LocalInterviewRoomColors.current.card, RoundedCornerShape(AppDimens.RadiusCard))
            .padding(dimensionResource(R.dimen.search_header_padding_v)),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(R.string.interview_question_of, question.mainIndex + 1, session.questionCount),
                color = onRoom.copy(alpha = ON_DARK_SECONDARY_ALPHA),
                style = MaterialTheme.typography.labelLarge,
            )
            Spacer(Modifier.weight(1f))
            Text(timer, color = JobspotColors.Orange, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(AppDimens.SpaceMd))
        val group = groupLabel(question.group).uppercase()
        Text(
            if (question.followUp) stringResource(R.string.interview_follow_up_group, group) else group,
            color = if (question.followUp) JobspotColors.Orange else JobspotColors.Lilac,
            style = MaterialTheme.typography.labelSmall,
        )
        question.ack?.let {
            Text(
                it,
                color = onRoom.copy(alpha = ON_DARK_ACK_ALPHA),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = dimensionResource(R.dimen.date_sheet_gap)),
            )
        }
        Text(
            question.question,
            color = onRoom,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.verticalScroll(rememberScrollState()).padding(top = dimensionResource(R.dimen.date_sheet_gap)),
        )
    }
}

@Composable
private fun HintContent(session: Interview) {
    Text(stringResource(R.string.interview_hint), style = MaterialTheme.typography.titleMedium)
    Text(stringResource(R.string.interview_star_title), style = MaterialTheme.typography.labelSmall, color = JobspotColors.Subtle)
    stringArrayResource(R.array.interview_star_hint).forEach { Text(it) }
    if (session.missingSkills.isNotEmpty()) {
        Text(stringResource(R.string.interview_missing_skills), style = MaterialTheme.typography.labelSmall, color = JobspotColors.Subtle)
        Text(session.missingSkills.take(MAX_MISSING_SKILLS).joinToString(stringResource(R.string.separator_middle_dot)))
    }
    Text(stringResource(R.string.interview_hint_timing), color = JobspotColors.Orange, style = MaterialTheme.typography.bodySmall)
}

@Composable
private fun RoadmapContent(session: Interview, current: Turn) {
    val mains = session.turns.filter { !it.followUp }
    Text(stringResource(R.string.interview_roadmap), style = MaterialTheme.typography.titleMedium)
    session.planGroups.forEachIndexed { index, group ->
        val opened = mains.getOrNull(index)
        val isCurrent = index == current.mainIndex
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "${index + 1}",
                color = if (isCurrent) JobspotColors.OnPrimary else JobspotColors.Subtle,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .size(dimensionResource(R.dimen.interview_roadmap_dot))
                    .background(if (isCurrent) JobspotColors.Primary else JobspotColors.LavenderLight, CircleShape)
                    .wrapContentSize(),
            )
            Spacer(Modifier.width(dimensionResource(R.dimen.search_gap)))
            Column {
                Text(groupLabel(group), style = MaterialTheme.typography.labelSmall, color = JobspotColors.Subtle)
                Text(
                    opened?.question ?: stringResource(R.string.interview_not_opened),
                    maxLines = 2,
                    color = if (opened != null) MaterialTheme.colorScheme.onSurface else JobspotColors.Subtle,
                )
            }
        }
    }
}

@Composable
private fun Pill(text: String, modifier: Modifier = Modifier) =
    Text(
        text,
        color = JobspotColors.OnPrimary,
        maxLines = 1,
        style = MaterialTheme.typography.labelLarge,
        modifier = modifier
            .background(LocalInterviewRoomColors.current.card, RoundedCornerShape(AppDimens.RadiusCard))
            .padding(horizontal = dimensionResource(R.dimen.search_list_gap), vertical = dimensionResource(R.dimen.search_gap)),
    )

@Composable
private fun RoomChip(text: String, modifier: Modifier, onClick: () -> Unit) =
    OutlinedButton(onClick, modifier, shape = RoundedCornerShape(AppDimens.RadiusCard)) {
        Text(text, color = JobspotColors.OnPrimary, textAlign = TextAlign.Center)
    }
