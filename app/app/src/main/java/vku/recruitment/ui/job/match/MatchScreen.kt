package vku.recruitment.ui.job.match

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel
import vku.recruitment.R
import vku.recruitment.data.models.JobMatch
import vku.recruitment.extension.compactText
import vku.recruitment.extension.toPercent
import vku.recruitment.ui.components.Action
import vku.recruitment.ui.components.Chips
import vku.recruitment.ui.components.ErrorText
import vku.recruitment.ui.components.MatchParts
import vku.recruitment.ui.components.Screen
import vku.recruitment.ui.components.Section
import vku.recruitment.ui.components.label
import vku.recruitment.ui.navigation.Routes
import vku.recruitment.ui.theme.AppDimens

@Composable
fun MatchScreen(
    id: Long,
    vm: MatchViewModel = koinViewModel(),
    onBack: () -> Unit,
    onNavigate: (String) -> Unit,
) {
    val match by vm.match.collectAsStateWithLifecycle()
    val error by vm.error.collectAsStateWithLifecycle()

    LaunchedEffect(id) { vm.loadMatch(id) }

    Screen(stringResource(R.string.match_title), onBack) {
        ErrorText(error)
        val current = match
        if (current == null) {
            if (error == null) {
                Box(Modifier.fillMaxWidth().padding(AppDimens.SpaceXxxl), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
        } else {
            MatchResult(current)
            Action(stringResource(R.string.match_edit_cv), { onNavigate(Routes.RESUMES) }, secondary = true)
            Action(stringResource(R.string.job_apply_now_short), { onNavigate(Routes.apply(id)) })
        }
    }
}

@Composable
private fun MatchResult(match: JobMatch) {
    Text(
        text = match.score?.let { stringResource(R.string.score_out_of_100, it.compactText()) }
            ?: stringResource(R.string.match_not_enough_data),
        style = MaterialTheme.typography.headlineLarge,
    )
    Text(match.explanation.orEmpty())
    Section(stringResource(R.string.match_matched_skills))
    Chips(match.matchedSkills.orEmpty())
    Section(stringResource(R.string.match_missing_skills))
    Chips(match.missingSkills.orEmpty())
    match.components.orEmpty().forEach { (key, part) ->
        Text(
            text = stringResource(R.string.match_part_value, label(MatchParts, key), part.value.toPercent()),
            style = MaterialTheme.typography.labelLarge,
        )
        LinearProgressIndicator(progress = { part.value.toFloat() }, modifier = Modifier.fillMaxWidth())
    }
    Text(stringResource(R.string.match_disclaimer), style = MaterialTheme.typography.bodyMedium)
}
