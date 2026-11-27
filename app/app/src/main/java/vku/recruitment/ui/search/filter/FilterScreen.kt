@file:OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)

package vku.recruitment.ui.search.filter

import vku.recruitment.ui.components.Action
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import org.koin.androidx.compose.koinViewModel
import vku.recruitment.R
import vku.recruitment.ui.components.LevelLabels
import vku.recruitment.ui.components.SearchableEmploymentLabels
import vku.recruitment.ui.components.Tag
import vku.recruitment.ui.components.WorkplaceLabels
import vku.recruitment.ui.components.resolved
import vku.recruitment.ui.theme.AppDimens
import vku.recruitment.ui.theme.JobspotColors
import vku.recruitment.ui.theme.Space
import vku.recruitment.ui.theme.textSize
import vku.recruitment.utils.FilterKeys

private const val SALARY_MIN_DEFAULT = 1_000f
private const val SALARY_MAX_DEFAULT = 30_000f
private const val SALARY_RANGE_END = 50_000f
private const val THOUSAND = 1_000

@Composable
fun FilterScreen(
    vm: FilterViewModel = koinViewModel(),
    onNavigateToSearch: () -> Unit,
    onBack: () -> Unit,
) {
    val values = vm.localFilters

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.filter_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = JobspotColors.Ink,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, stringResource(R.string.action_back))
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
        bottomBar = { FilterActions(onReset = vm::resetFilters, onApply = { vm.applyFilters(onNavigateToSearch) }) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Space.Page)
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(AppDimens.SpaceXl),
        ) {
            FilterSectionTitle(stringResource(R.string.filter_posted))
            val postedOptions = listOf(
                "" to stringResource(R.string.filter_posted_any),
                "1" to stringResource(R.string.filter_posted_day),
                "7" to stringResource(R.string.filter_posted_week),
                "30" to stringResource(R.string.filter_posted_month),
            )
            val postedDays = values[FilterKeys.POSTED_DAYS].orEmpty()
            postedOptions.forEach { (key, text) ->
                RadioRow(text, selected = postedDays == key) { values[FilterKeys.POSTED_DAYS] = key }
            }

            HorizontalDivider(color = JobspotColors.Border)

            FilterSectionTitle(stringResource(R.string.filter_workplace))
            val workplace = values[FilterKeys.WORKPLACE].orEmpty()
            WorkplaceLabels.resolved().forEach { (key, text) ->
                RadioRow(text, selected = workplace == key) { values.toggle(FilterKeys.WORKPLACE, key) }
            }

            HorizontalDivider(color = JobspotColors.Border)

            FilterSectionTitle(stringResource(R.string.filter_job_type))
            TagGroup(SearchableEmploymentLabels.resolved(), values[FilterKeys.EMPLOYMENT_TYPE]) {
                values.toggle(FilterKeys.EMPLOYMENT_TYPE, it)
            }

            HorizontalDivider(color = JobspotColors.Border)

            FilterSectionTitle(stringResource(R.string.filter_level))
            TagGroup(LevelLabels.resolved(), values[FilterKeys.LEVEL]) { values.toggle(FilterKeys.LEVEL, it) }

            HorizontalDivider(color = JobspotColors.Border)

            FilterSectionTitle(stringResource(R.string.filter_salary))
            SalaryRange(
                start = (values[FilterKeys.SALARY_MIN]?.toFloatOrNull() ?: SALARY_MIN_DEFAULT).coerceAtLeast(0f),
                end = values[FilterKeys.SALARY_MAX]?.toFloatOrNull() ?: SALARY_MAX_DEFAULT,
            ) { start, end ->
                values[FilterKeys.SALARY_MIN] = start.toLong().toString()
                values[FilterKeys.SALARY_MAX] = end.toLong().toString()
            }

            Spacer(Modifier.height(AppDimens.SpaceXxxl))
        }
    }
}

/** Sets [key] to [value], or clears it when it already has that value. */
private fun MutableMap<String, String>.toggle(key: String, value: String) {
    this[key] = if (this[key] == value) "" else value
}

@Composable
private fun FilterActions(onReset: () -> Unit, onApply: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = AppDimens.ElevationLg,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = Space.Page, vertical = dimensionResource(R.dimen.bottom_action_padding)),
            horizontalArrangement = Arrangement.spacedBy(AppDimens.SpaceLg),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Action(stringResource(R.string.filter_reset), onReset, secondary = true, modifier = Modifier.weight(RESET_WEIGHT))
            Action(stringResource(R.string.filter_apply), onApply, modifier = Modifier.weight(APPLY_WEIGHT))
        }
    }
}

private const val RESET_WEIGHT = 0.38f
private const val APPLY_WEIGHT = 0.62f

@Composable
private fun RadioRow(text: String, selected: Boolean, onSelect: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onSelect),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(
            selected = selected,
            onClick = onSelect,
            colors = RadioButtonDefaults.colors(
                selectedColor = JobspotColors.Orange,
                unselectedColor = JobspotColors.Subtle,
            ),
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = textSize(R.dimen.text_title_small)),
            color = JobspotColors.Ink,
            modifier = Modifier.padding(start = AppDimens.SpaceSm),
        )
    }
}

@Composable
private fun TagGroup(options: Map<String, String>, selected: String?, onToggle: (String) -> Unit) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(AppDimens.SpaceSm),
        verticalArrangement = Arrangement.spacedBy(AppDimens.SpaceSm),
    ) {
        options.forEach { (key, text) -> Tag(text, selected == key) { onToggle(key) } }
    }
}

@Composable
private fun SalaryRange(start: Float, end: Float, onChange: (Float, Float) -> Unit) {
    val safeEnd = end.coerceAtLeast(start)
    val trackHeight = dimensionResource(R.dimen.slider_track_height)
    val lineWidth = dimensionResource(R.dimen.slider_line_width)
    // Theme colours are composable reads: resolve them before drawing.
    val trackColor = JobspotColors.SliderTrack
    val activeColor = JobspotColors.Orange

    RangeSlider(
        value = start..safeEnd,
        onValueChange = { onChange(it.start, it.endInclusive) },
        valueRange = 0f..SALARY_RANGE_END,
        startThumb = { SalaryThumb() },
        endThumb = { SalaryThumb() },
        track = { state ->
            Canvas(Modifier.fillMaxWidth().height(trackHeight)) {
                val span = state.valueRange.endInclusive - state.valueRange.start
                val from = (state.activeRangeStart - state.valueRange.start) / span
                val to = (state.activeRangeEnd - state.valueRange.start) / span
                val stroke = lineWidth.toPx()
                drawLine(trackColor, Offset(0f, center.y), Offset(size.width, center.y), stroke)
                drawLine(activeColor, Offset(size.width * from, center.y), Offset(size.width * to, center.y), stroke)
            }
        },
    )
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        listOf(start, safeEnd).forEach { value ->
            Text(
                text = stringResource(R.string.filter_salary_usd, value.toLong() / THOUSAND),
                style = MaterialTheme.typography.titleMedium,
                color = JobspotColors.Ink,
            )
        }
    }
}

@Composable
private fun FilterSectionTitle(title: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text = title, style = MaterialTheme.typography.titleMedium, color = JobspotColors.Ink)
        Icon(
            imageVector = Icons.Outlined.KeyboardArrowUp,
            contentDescription = null,
            tint = JobspotColors.Ink,
            modifier = Modifier.size(dimensionResource(R.dimen.icon_small)),
        )
    }
}

@Composable
private fun SalaryThumb() {
    val thumb: Dp = dimensionResource(R.dimen.slider_thumb)
    Box(
        Modifier
            .size(thumb)
            .background(JobspotColors.Surface, CircleShape)
            .border(dimensionResource(R.dimen.slider_line_width), JobspotColors.Orange, CircleShape),
    )
}
