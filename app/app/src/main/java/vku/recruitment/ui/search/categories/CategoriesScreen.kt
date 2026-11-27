package vku.recruitment.ui.search.categories

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import org.koin.androidx.compose.koinViewModel
import vku.recruitment.R
import vku.recruitment.ui.components.CategoryLabels
import vku.recruitment.ui.components.Field
import vku.recruitment.ui.components.Panel
import vku.recruitment.ui.components.Screen
import vku.recruitment.ui.components.resolved
import vku.recruitment.ui.navigation.Routes
import vku.recruitment.ui.theme.AppDimens
import vku.recruitment.ui.theme.JobspotColors

private const val COLUMNS = 2

@Composable
fun CategoriesScreen(
    vm: CategoriesViewModel = koinViewModel(),
    onNavigate: (String) -> Unit,
    onBack: () -> Unit,
) {
    var query by rememberSaveable { mutableStateOf("") }
    // API key -> Vietnamese name, filtered by the search box.
    val categories = CategoryLabels.resolved().filterValues { it.contains(query, ignoreCase = true) }

    Screen(stringResource(R.string.categories_title), onBack) {
        Field("", query, { query = it }, stringResource(R.string.categories_search))
        categories.entries.chunked(COLUMNS).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(AppDimens.SpaceLg)) {
                row.forEach { (key, name) ->
                    Panel(
                        Modifier.weight(1f),
                        onClick = {
                            vm.select(key)
                            onNavigate(Routes.SEARCH)
                        },
                    ) {
                        Icon(Icons.Outlined.WorkOutline, null, tint = JobspotColors.Primary)
                        Text(name, style = MaterialTheme.typography.titleMedium)
                    }
                }
                repeat(COLUMNS - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}
