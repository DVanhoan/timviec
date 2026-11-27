package vku.recruitment.ui.interview

import vku.recruitment.ui.components.softCard
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import vku.recruitment.R
import vku.recruitment.data.models.Interview
import vku.recruitment.ui.components.Action
import vku.recruitment.ui.components.Screen
import vku.recruitment.ui.theme.AppDimens
import vku.recruitment.ui.theme.JobspotColors

private const val MAX_CRITERION_SCORE = 10f
private const val RADAR_SCALE = 0.85f
private const val RADAR_WEIGHT = 1.3f
private const val RADAR_FILL_ALPHA = 0.25f
private const val RADAR_GRID_STROKE = 2f
private const val RADAR_LINE_STROKE = 4f
private const val STRENGTH_BACKGROUND_ALPHA = 0.12f
private val radarRings = listOf(0.25f, 0.5f, 0.75f, 1f)

/** S-08: kết quả buổi phỏng vấn từ backend. */
@Composable
fun InterviewResultScreen(vm: InterviewViewModel, onQuestion: (Int) -> Unit, onHome: () -> Unit) {
    val result = vm.current ?: run { LaunchedEffect(Unit) { onHome() }; return }
    Screen(
        title = stringResource(R.string.interview_result_title),
        back = onHome,
        bottom = {
            Column(Modifier.padding(AppDimens.SpaceLg)) {
                Action(stringResource(R.string.applied_home), onHome)
            }
        },
    ) {
        Text(
            stringResource(R.string.interview_result_meta, result.role, result.level, result.answered, result.questionCount),
            color = JobspotColors.Muted,
        )
        val overall = result.overall
        if (overall == null) {
            Notice(
                stringResource(
                    if (result.status == Interview.STATUS_INSUFFICIENT) R.string.interview_result_insufficient else R.string.interview_result_no_score,
                ),
            )
            return@Screen
        }
        if (result.answered < result.questionCount) {
            Notice(stringResource(R.string.interview_result_partial, result.answered, result.questionCount))
        }
        ScoreCard(result, overall)
        Text(stringResource(R.string.interview_ai_disclaimer), style = MaterialTheme.typography.bodySmall, color = JobspotColors.Subtle)
        if (result.summary.isNotBlank()) Text(result.summary)

        Text(stringResource(R.string.interview_criteria), style = MaterialTheme.typography.titleMedium)
        result.criteria.forEach { criterion ->
            Column(verticalArrangement = Arrangement.spacedBy(AppDimens.SpaceXs)) {
                Row {
                    Text(criterionLabel(criterion.code), Modifier.weight(1f))
                    Text(stringResource(R.string.interview_score_10, criterion.score), fontWeight = FontWeight.Bold)
                }
                LinearProgressIndicator(progress = { criterion.score / MAX_CRITERION_SCORE }, Modifier.fillMaxWidth())
                Text(criterion.reason.orEmpty(), style = MaterialTheme.typography.bodySmall, color = JobspotColors.Muted)
            }
        }
        if (result.strengths.isNotEmpty()) {
            BulletBlock(stringResource(R.string.interview_strengths), JobspotColors.Green.copy(alpha = STRENGTH_BACKGROUND_ALPHA), result.strengths)
        }
        if (result.improvements.isNotEmpty()) {
            BulletBlock(stringResource(R.string.interview_improvements), JobspotColors.OrangeLight, result.improvements)
        }

        Text(stringResource(R.string.interview_each_question), style = MaterialTheme.typography.titleMedium)
        result.turns.forEach { turn ->
            val evaluation = result.questions.firstOrNull { it.index == turn.position }
            val shape = RoundedCornerShape(AppDimens.RadiusMd)
            Row(
                Modifier
                    .fillMaxWidth()
                    .clickable { onQuestion(turn.position) }
                    .softCard(shape)
                    .padding(dimensionResource(R.dimen.search_list_gap)),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        stringResource(R.string.job_info_pair, turnLabel(turn), groupLabel(turn.group)),
                        style = MaterialTheme.typography.labelSmall,
                        color = JobspotColors.Subtle,
                    )
                    Text(turn.question, maxLines = 2)
                    if (turn.answer == null) {
                        Text(stringResource(R.string.interview_not_answered), style = MaterialTheme.typography.bodySmall, color = JobspotColors.Subtle)
                    }
                }
                Text(
                    evaluation?.let { stringResource(R.string.interview_score_10, it.score) } ?: stringResource(R.string.interview_no_score_mark),
                    fontWeight = FontWeight.Bold,
                    color = JobspotColors.Primary,
                    modifier = Modifier.padding(start = dimensionResource(R.dimen.search_gap)),
                )
            }
        }
    }
}

@Composable
private fun Notice(text: String) {
    Box(
        Modifier
            .fillMaxWidth()
            .background(JobspotColors.OrangeLight, RoundedCornerShape(AppDimens.RadiusMd))
            .padding(dimensionResource(R.dimen.search_list_gap)),
    ) {
        Text(text, color = JobspotColors.OnLavender)
    }
}

@Composable
private fun ScoreCard(result: Interview, overall: Int) {
    val shape = RoundedCornerShape(AppDimens.RadiusLg)
    Row(
        Modifier
            .fillMaxWidth()
            .softCard(shape)
            .padding(dimensionResource(R.dimen.search_header_padding_v)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
            Text("$overall", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold, color = JobspotColors.Primary)
            Text(stringResource(R.string.interview_total_score), style = MaterialTheme.typography.bodySmall, color = JobspotColors.Muted)
            Text(result.label.orEmpty(), fontWeight = FontWeight.Bold, color = JobspotColors.Orange)
        }
        Radar(
            result.criteria.map { criterionLabel(it.code) to it.score },
            Modifier.weight(RADAR_WEIGHT).height(dimensionResource(R.dimen.interview_radar_height)),
        )
    }
}

@Composable
private fun BulletBlock(title: String, background: Color, items: List<String>) =
    Column(
        Modifier
            .fillMaxWidth()
            .background(background, RoundedCornerShape(AppDimens.RadiusMd))
            .padding(AppDimens.SpaceLg),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.date_sheet_gap)),
    ) {
        Text(title, fontWeight = FontWeight.Bold, color = JobspotColors.OnLavender)
        items.forEach { Text(stringResource(R.string.interview_bullet, it)) }
    }

/** Spider chart of the criteria scores (0–10). */
@Composable
private fun Radar(items: List<Pair<String, Int>>, modifier: Modifier) {
    val grid = JobspotColors.Border
    val fill = JobspotColors.Primary
    Canvas(modifier) {
        val center = Offset(size.width / 2, size.height / 2)
        val radius = minOf(size.width, size.height) / 2 * RADAR_SCALE
        val count = items.size
        fun point(i: Int, fraction: Float) = Offset(
            center.x + radius * fraction * cos(-PI / 2 + 2 * PI * i / count).toFloat(),
            center.y + radius * fraction * sin(-PI / 2 + 2 * PI * i / count).toFloat(),
        )
        fun polygon(fractionAt: (Int) -> Float) = Path().apply {
            items.indices.forEach { i ->
                val p = point(i, fractionAt(i))
                if (i == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y)
            }
            close()
        }
        radarRings.forEach { ring -> drawPath(polygon { ring }, grid, style = Stroke(RADAR_GRID_STROKE)) }
        val data = polygon { items[it].second / MAX_CRITERION_SCORE }
        drawPath(data, fill.copy(alpha = RADAR_FILL_ALPHA))
        drawPath(data, fill, style = Stroke(RADAR_LINE_STROKE))
    }
}
