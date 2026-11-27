package vku.recruitment.ui.job.applied

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel
import vku.recruitment.R
import vku.recruitment.ui.components.Action
import vku.recruitment.ui.components.Art
import vku.recruitment.ui.components.JobHeader
import vku.recruitment.ui.components.Screen
import vku.recruitment.ui.navigation.Routes
import vku.recruitment.ui.theme.AppDimens
import vku.recruitment.ui.theme.JobspotColors

/** Shown after a successful application to job [id]. */
@Composable
fun AppliedScreen(
    id: Long,
    vm: AppliedViewModel = koinViewModel(),
    onNavigate: (String) -> Unit,
) {
    val job by vm.job.collectAsStateWithLifecycle()

    LaunchedEffect(id) { vm.loadJob(id) }

    Screen("") {
        job?.let { JobHeader(it) }
        Box(Modifier.fillMaxWidth().padding(vertical = AppDimens.SpaceXxl), contentAlignment = Alignment.Center) {
            Art(R.drawable.application_success_art, dimensionResource(R.dimen.applied_art))
        }
        Text(
            text = stringResource(R.string.applied_title),
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.headlineLarge,
            color = JobspotColors.BrandText,
            textAlign = TextAlign.Center,
        )
        Text(
            text = stringResource(R.string.applied_subtitle),
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.bodyMedium,
            color = JobspotColors.Muted,
            textAlign = TextAlign.Center,
        )
        Action(stringResource(R.string.applied_similar), { onNavigate(Routes.RECOMMENDATIONS) }, secondary = true)
        Action(stringResource(R.string.applied_home), { onNavigate(Routes.HOME) })
    }
}
