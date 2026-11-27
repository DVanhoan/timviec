package vku.recruitment.ui.interview

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import vku.recruitment.R
import vku.recruitment.ui.components.Screen
import vku.recruitment.ui.theme.AppDimens
import vku.recruitment.ui.theme.JobspotColors

private const val STRENGTH_BACKGROUND_ALPHA = 0.12f

/** S-09: chi tiết một câu từ kết quả thật. Thử lại câu chưa có ở backend nên chưa hiện nút. */
@Composable
fun InterviewQuestionDetailScreen(vm: InterviewViewModel, position: Int, onBack: () -> Unit) {
    val session = vm.current
    val turn = session?.turns?.firstOrNull { it.position == position }
    if (session == null || turn == null) {
        LaunchedEffect(Unit) { onBack() }
        return
    }
    val evaluation = session.questions.firstOrNull { it.index == position }
    val answer = turn.answer

    Screen(title = turnLabel(turn), back = onBack) {
        Text(groupLabel(turn.group).uppercase(), style = MaterialTheme.typography.labelSmall, color = JobspotColors.Subtle)
        Text(turn.question, style = MaterialTheme.typography.titleMedium)
        if (answer == null || evaluation == null) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(AppDimens.RadiusMd))
                    .padding(AppDimens.SpaceLg),
            ) {
                Text(stringResource(R.string.interview_question_unanswered), color = JobspotColors.Muted)
            }
            return@Screen
        }
        Text(
            stringResource(R.string.interview_score_10, evaluation.score),
            style = MaterialTheme.typography.headlineMedium,
            color = JobspotColors.Primary,
        )
        Block(stringResource(R.string.interview_transcript), JobspotColors.LavenderLight) { Text(answer) }
        if (evaluation.strengths.isNotEmpty()) {
            Block(stringResource(R.string.interview_strengths), JobspotColors.Green.copy(alpha = STRENGTH_BACKGROUND_ALPHA)) {
                evaluation.strengths.forEach { Text(stringResource(R.string.interview_bullet, it)) }
            }
        }
        if (evaluation.improvements.isNotEmpty()) {
            Block(stringResource(R.string.interview_improvements), JobspotColors.OrangeLight) {
                evaluation.improvements.forEach { Text(stringResource(R.string.interview_bullet, it)) }
            }
        }
        evaluation.feedback?.takeIf { it.isNotBlank() }?.let {
            Block(stringResource(R.string.interview_ai_feedback), MaterialTheme.colorScheme.surfaceVariant) { Text(it) }
        }
        evaluation.better?.takeIf { it.isNotBlank() }?.let {
            Block(stringResource(R.string.interview_better_answer), JobspotColors.LavenderLight) { Text(it) }
        }
        Text(stringResource(R.string.interview_ai_disclaimer), style = MaterialTheme.typography.bodySmall, color = JobspotColors.Subtle)
    }
}

@Composable
private fun Block(title: String, background: Color, content: @Composable ColumnScope.() -> Unit) =
    Column(
        Modifier
            .fillMaxWidth()
            .background(background, RoundedCornerShape(AppDimens.RadiusMd))
            .padding(AppDimens.SpaceLg),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.date_sheet_gap)),
    ) {
        Text(title, fontWeight = FontWeight.Bold, color = JobspotColors.OnLavender)
        content()
    }
