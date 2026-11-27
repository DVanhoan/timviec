package vku.recruitment.ui.job.recommendations

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel
import vku.recruitment.R
import vku.recruitment.data.models.Recommendation
import vku.recruitment.extension.compactText
import vku.recruitment.ui.components.Action
import vku.recruitment.ui.components.Empty
import vku.recruitment.ui.components.ErrorText
import vku.recruitment.ui.components.JobCard
import vku.recruitment.ui.components.Screen
import vku.recruitment.ui.navigation.Routes

@Composable
fun RecommendationsScreen(
    vm: RecommendationsViewModel = koinViewModel(),
    onNavigate: (String) -> Unit,
    onBack: () -> Unit,
) {
    val items by vm.recommendations.collectAsStateWithLifecycle()
    val loading by vm.loading.collectAsStateWithLifecycle()
    val error by vm.error.collectAsStateWithLifecycle()

    Screen(stringResource(R.string.recommendations_title), onBack) {
        Action(stringResource(R.string.recommendations_pick_cv), { onNavigate(Routes.RESUMES) }, secondary = true)
        Action(stringResource(R.string.recommendations_preferences), { onNavigate(Routes.JOB_PREFERENCES) }, secondary = true)
        ErrorText(error)

        if (items.isEmpty() && !loading && error == null) {
            Empty(stringResource(R.string.recommendations_empty_title), stringResource(R.string.recommendations_empty_subtitle))
        }
        items.forEach { RecommendationItem(it, onNavigate) }
    }
}

@Composable
private fun RecommendationItem(item: Recommendation, onNavigate: (String) -> Unit) {
    val score = item.match?.score?.compactText() ?: stringResource(R.string.match_not_enough_data)
    Text(stringResource(R.string.recommendations_fit, score), color = MaterialTheme.colorScheme.tertiary)
    item.preference?.reasons?.takeIf { it.isNotEmpty() }?.let { reasons ->
        Text(
            stringResource(R.string.recommendations_preference_fit, reasons.joinToString(", ")),
            color = MaterialTheme.colorScheme.secondary,
        )
    }
    JobCard(item.job, onNavigate)
}
