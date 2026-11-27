package vku.recruitment.ui.search

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel
import vku.recruitment.R
import vku.recruitment.ui.components.Empty
import vku.recruitment.ui.components.ErrorText
import vku.recruitment.ui.components.JobCard
import vku.recruitment.ui.components.Paging
import vku.recruitment.ui.components.Tag
import vku.recruitment.ui.navigation.Routes
import vku.recruitment.ui.theme.AppDimens
import vku.recruitment.ui.theme.JobspotColors
import vku.recruitment.ui.theme.Space
import vku.recruitment.ui.theme.textSize

@Composable
fun SearchScreen(
    vm: SearchViewModel = koinViewModel(),
    onNavigate: (String) -> Unit,
    onBack: () -> Unit,
) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val loading by vm.loading.collectAsStateWithLifecycle()
    val error by vm.error.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState()),
        ) {
            SearchHeader(
                query = state.query,
                location = state.location,
                onQueryChange = vm::onQueryChange,
                onLocationChange = vm::onLocationChange,
                onBack = onBack,
            )
            QuickChips(
                onFilter = { onNavigate(Routes.FILTER) },
                onKeyword = vm::applyKeyword,
                onFullTime = vm::applyFullTime,
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Space.Page),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.search_list_gap)),
            ) {
                ErrorText(error)
                if (loading) {
                    Box(
                        Modifier.fillMaxWidth().padding(top = AppDimens.SpaceXxxl),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(color = JobspotColors.PrimaryDark)
                    }
                } else if (state.jobs.isEmpty()) {
                    Empty(
                        title = stringResource(R.string.search_empty_title),
                        subtitle = stringResource(R.string.search_empty_subtitle),
                        action = stringResource(R.string.search_clear_filters),
                        onAction = vm::clearFilters,
                    )
                }
                state.jobs.forEach { job ->
                    JobCard(job = job, go = onNavigate, save = { vm.toggleSave(job) })
                }
                Paging(state.page, state.lastPage, vm::goToPage)
            }
        }
    }
}

@Composable
private fun SearchHeader(
    query: String,
    location: String,
    onQueryChange: (String) -> Unit,
    onLocationChange: (String) -> Unit,
    onBack: () -> Unit,
) {
    val corner = dimensionResource(R.dimen.search_header_radius)
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(bottomStart = corner, bottomEnd = corner),
        color = Color.Transparent,
        shadowElevation = AppDimens.ElevationMd,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(JobspotColors.NavyGradStart, JobspotColors.NavyGradEnd)))
                .statusBarsPadding()
                .padding(horizontal = AppDimens.SpaceXl, vertical = dimensionResource(R.dimen.search_header_padding_v)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.search_list_gap)),
        ) {
            IconButton(onClick = onBack, modifier = Modifier.size(AppDimens.AvatarSm)) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = stringResource(R.string.action_back),
                    tint = JobspotColors.OnPrimary,
                )
            }
            HeaderField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = stringResource(R.string.search_query_hint),
                icon = Icons.Outlined.Search,
                iconTint = JobspotColors.Subtle,
            )
            HeaderField(
                value = location,
                onValueChange = onLocationChange,
                placeholder = stringResource(R.string.search_location_hint),
                icon = Icons.Outlined.LocationOn,
                iconTint = JobspotColors.Orange,
            )
        }
    }
}

/** White search field on the dark header. */
@Composable
private fun HeaderField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    icon: ImageVector,
    iconTint: Color,
) {
    val textStyle = MaterialTheme.typography.bodyLarge.copy(fontSize = textSize(R.dimen.text_title_small))
    Surface(
        modifier = Modifier.fillMaxWidth().height(AppDimens.ControlHeight),
        shape = RoundedCornerShape(AppDimens.RadiusMd),
        color = JobspotColors.Surface,
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = dimensionResource(R.dimen.search_field_padding)),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.search_gap)),
        ) {
            Icon(icon, null, tint = iconTint, modifier = Modifier.size(AppDimens.IconMd))
            TextField(
                value = value,
                onValueChange = onValueChange,
                placeholder = { Text(placeholder, style = textStyle, color = JobspotColors.Subtle) },
                textStyle = textStyle.copy(color = JobspotColors.Ink),
                modifier = Modifier.fillMaxWidth(),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                ),
                singleLine = true,
            )
        }
    }
}

@Composable
private fun QuickChips(onFilter: () -> Unit, onKeyword: (String) -> Unit, onFullTime: () -> Unit) {
    val seniorDesign = stringResource(R.string.search_chip_senior_design)
    val design = stringResource(R.string.search_chip_design)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Space.Page, vertical = dimensionResource(R.dimen.search_list_gap)),
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.search_gap)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            modifier = Modifier
                .size(dimensionResource(R.dimen.search_filter_button))
                .clickable(onClick = onFilter),
            shape = RoundedCornerShape(dimensionResource(R.dimen.search_gap)),
            color = JobspotColors.PrimaryDark,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Outlined.Tune,
                    contentDescription = stringResource(R.string.home_filter),
                    tint = JobspotColors.OnPrimary,
                    modifier = Modifier.size(dimensionResource(R.dimen.icon_small)),
                )
            }
        }
        Tag(seniorDesign, false) { onKeyword(seniorDesign) }
        Tag(design, false) { onKeyword(design) }
        Tag(stringResource(R.string.employment_full_time), false, onFullTime)
    }
}
