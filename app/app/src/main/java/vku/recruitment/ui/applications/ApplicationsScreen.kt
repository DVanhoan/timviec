package vku.recruitment.ui.applications

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel
import vku.recruitment.R
import vku.recruitment.extension.timeAgo
import vku.recruitment.ui.components.ApplicationStatusLabels
import vku.recruitment.ui.components.Empty
import vku.recruitment.ui.components.ErrorText
import vku.recruitment.ui.components.Panel
import vku.recruitment.ui.components.Screen
import vku.recruitment.ui.components.label
import vku.recruitment.ui.navigation.Routes

@Composable
fun ApplicationsScreen(
    vm: ApplicationsViewModel = koinViewModel(),
    onNavigate: (String) -> Unit,
    onBack: () -> Unit,
) {
    val applications by vm.applications.collectAsStateWithLifecycle()
    val loading by vm.loading.collectAsStateWithLifecycle()
    val error by vm.error.collectAsStateWithLifecycle()

    Screen(stringResource(R.string.applications_title), onBack) {
        ErrorText(error)
        if (applications.isEmpty() && !loading) {
            Empty(
                stringResource(R.string.applications_empty_title),
                stringResource(R.string.applications_empty_subtitle),
                R.drawable.empty_search_art,
                stringResource(R.string.saved_find_jobs),
            ) { onNavigate(Routes.SEARCH) }
        }

        applications.forEach { application ->
            Panel(onClick = { onNavigate(Routes.application(application.id)) }) {
                Text(application.job?.title.orEmpty(), style = MaterialTheme.typography.titleMedium)
                Text(label(ApplicationStatusLabels, application.status))
                Text(timeAgo(application.updatedAt.orEmpty()), style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
