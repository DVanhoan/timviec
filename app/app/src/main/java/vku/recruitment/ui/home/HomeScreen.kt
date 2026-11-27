package vku.recruitment.ui.home

import androidx.annotation.DimenRes
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalInspectionMode
import vku.recruitment.ui.components.appearIn
import vku.recruitment.ui.components.bounceClick
import vku.recruitment.ui.components.softCard
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel
import vku.recruitment.R
import vku.recruitment.extension.compactCount
import vku.recruitment.data.models.Dashboard
import vku.recruitment.ui.components.Art
import vku.recruitment.ui.components.Avatar
import vku.recruitment.ui.components.ErrorText
import vku.recruitment.ui.components.JobCard
import vku.recruitment.ui.components.Screen
import vku.recruitment.ui.components.Section
import vku.recruitment.ui.navigation.Routes
import vku.recruitment.ui.theme.AppDimens
import vku.recruitment.ui.theme.JobspotColors
import vku.recruitment.ui.theme.textSize

private const val BANNER_TEXT_WIDTH = 0.8f
private const val BANNER_SUBTITLE_ALPHA = 0.82f
private const val BANNER_RING_ALPHA = 0.08f
private const val BANNER_GLASS_ALPHA = 0.14f
private const val FLOAT_MILLIS = 2600

@Composable
fun HomeScreen(
    vm: HomeViewModel = koinViewModel(),
    onNavigate: (String) -> Unit,
    bottomBar: @Composable () -> Unit = {},
) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val loading by vm.loading.collectAsStateWithLifecycle()
    val error by vm.error.collectAsStateWithLifecycle()

    Screen("", bottom = bottomBar) {
        Greeting(name = state.user?.name.orEmpty(), onNavigate = onNavigate, modifier = Modifier.appearIn(0))
        ErrorText(error)
        InterviewBanner(
            onStart = { onNavigate(Routes.interviewSetup()) },
            onHistory = { onNavigate(Routes.INTERVIEW_HISTORY) },
            modifier = Modifier.appearIn(1),
        )
        SearchBar(
            onSearch = { onNavigate(Routes.SEARCH) },
            onFilter = { onNavigate(Routes.FILTER) },
            modifier = Modifier.appearIn(2),
        )

        Column(Modifier.appearIn(3), verticalArrangement = Arrangement.spacedBy(AppDimens.SpaceXl)) {
            Section(stringResource(R.string.home_quick_find), stringResource(R.string.action_see_all)) {
                onNavigate(Routes.CATEGORIES)
            }
            state.dashboard?.let { dashboard ->
                QuickFilters(
                    dashboard = dashboard,
                    onRemote = { vm.showRemote(); onNavigate(Routes.SEARCH) },
                    onFullTime = { vm.showFullTime(); onNavigate(Routes.SEARCH) },
                    onPartTime = { vm.showPartTime(); onNavigate(Routes.SEARCH) },
                )
            }
        }

        Section(stringResource(R.string.home_recent_jobs), stringResource(R.string.action_see_all)) {
            onNavigate(Routes.SEARCH)
        }
        if (state.recentJobs.isEmpty() && !loading) {
            Text(
                text = stringResource(R.string.home_no_jobs),
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = textSize(R.dimen.text_title_small)),
                color = JobspotColors.Muted,
            )
        }
        state.recentJobs.forEachIndexed { index, job ->
            JobCard(job = job, go = onNavigate, save = { vm.toggleSave(job) }, modifier = Modifier.appearIn(4 + index))
        }
    }
}

@Composable
private fun Greeting(name: String, onNavigate: (String) -> Unit, modifier: Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.home_hello),
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = textSize(R.dimen.text_home_hello)),
                color = JobspotColors.Muted,
            )
            Text(
                text = stringResource(R.string.home_name, name),
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = JobspotColors.Ink,
                maxLines = 1,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(AppDimens.SpaceMd)) {
            RoundIcon(Icons.Outlined.Notifications, stringResource(R.string.home_notifications)) {
                onNavigate(Routes.NOTIFICATIONS)
            }
            RoundIcon(Icons.Outlined.BookmarkBorder, stringResource(R.string.nav_saved)) { onNavigate(Routes.SAVED) }
        }
    }
}

@Composable
private fun RoundIcon(icon: ImageVector, description: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(dimensionResource(R.dimen.home_round_icon))
            .bounceClick(onClick = onClick)
            .softCard(CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, description, tint = JobspotColors.Ink, modifier = Modifier.size(AppDimens.IconMd))
    }
}

/** Hero card: deep brand gradient, faint rings, a floating AI spark and two actions. */
@Composable
private fun InterviewBanner(onStart: () -> Unit, onHistory: () -> Unit, modifier: Modifier) {
    val onBanner = JobspotColors.OnPrimary
    val shape = RoundedCornerShape(dimensionResource(R.dimen.home_banner_radius))
    val ring = onBanner.copy(alpha = BANNER_RING_ALPHA)
    val glass = onBanner.copy(alpha = BANNER_GLASS_ALPHA)
    val buttonPadding = PaddingValues(
        horizontal = dimensionResource(R.dimen.home_banner_button_padding_h),
        vertical = dimensionResource(R.dimen.home_banner_button_padding_v),
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .bounceClick(onClick = onStart)
            .shadow(
                dimensionResource(R.dimen.shadow_button),
                shape,
                ambientColor = JobspotColors.BrandEnd,
                spotColor = JobspotColors.BrandEnd,
            )
            .clip(shape)
            .background(Brush.linearGradient(listOf(JobspotColors.NavyGradStart, JobspotColors.NavyGradEnd)))
            .drawBehind {
                drawCircle(ring, radius = size.width * 0.42f, center = Offset(size.width * 0.98f, size.height * 0.05f))
                drawCircle(ring, radius = size.width * 0.28f, center = Offset(size.width * 0.92f, size.height * 1.05f))
            }
            .padding(dimensionResource(R.dimen.home_banner_padding)),
    ) {
        FloatingSpark(Modifier.align(Alignment.TopEnd))
        Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.home_banner_gap))) {
            Text(
                text = stringResource(R.string.home_interview_badge),
                modifier = Modifier
                    .background(glass, CircleShape)
                    .padding(
                        horizontal = dimensionResource(R.dimen.home_badge_padding_h),
                        vertical = dimensionResource(R.dimen.home_badge_padding_v),
                    ),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = onBanner,
            )
            Text(
                text = stringResource(R.string.home_interview_title),
                color = onBanner,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold,
                    lineHeight = textSize(R.dimen.line_home_banner),
                ),
            )
            Text(
                text = stringResource(R.string.home_interview_subtitle),
                modifier = Modifier.fillMaxWidth(BANNER_TEXT_WIDTH),
                color = onBanner.copy(alpha = BANNER_SUBTITLE_ALPHA),
                style = MaterialTheme.typography.bodyMedium,
            )
            Spacer(Modifier.height(AppDimens.SpaceXs))
            Row(horizontalArrangement = Arrangement.spacedBy(AppDimens.SpaceMd), verticalAlignment = Alignment.CenterVertically) {
                Row(
                    modifier = Modifier
                        .bounceClick(onClick = onStart)
                        .background(JobspotColors.Orange, CircleShape)
                        .padding(buttonPadding),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AppDimens.SpaceXs),
                ) {
                    Text(
                        text = stringResource(R.string.home_interview_start),
                        maxLines = 1,
                        color = onBanner,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    )
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = onBanner, modifier = Modifier.size(AppDimens.IconSm))
                }
                Box(
                    modifier = Modifier
                        .size(dimensionResource(R.dimen.home_history_button))
                        .bounceClick(onClick = onHistory)
                        .background(glass, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Outlined.History,
                        stringResource(R.string.home_interview_history),
                        tint = onBanner,
                        modifier = Modifier.size(AppDimens.IconMd),
                    )
                }
            }
        }
    }
}

/** The AI spark in the banner: a frosted circle that bobs gently up and down. */
@Composable
private fun FloatingSpark(modifier: Modifier) {
    val lift = dimensionResource(R.dimen.home_spark_lift)
    val offset = if (LocalInspectionMode.current) {
        0f
    } else {
        val transition = rememberInfiniteTransition(label = "spark")
        val value by transition.animateFloat(
            initialValue = -1f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(FLOAT_MILLIS, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "bob",
        )
        value
    }
    Box(
        modifier = modifier
            .graphicsLayer { translationY = offset * lift.toPx() }
            .size(dimensionResource(R.dimen.home_spark_size))
            .background(JobspotColors.OnPrimary.copy(alpha = BANNER_GLASS_ALPHA), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            Icons.Filled.AutoAwesome,
            null,
            tint = JobspotColors.Orange,
            modifier = Modifier.size(dimensionResource(R.dimen.home_spark_icon)),
        )
    }
}

@Composable
private fun SearchBar(onSearch: () -> Unit, onFilter: () -> Unit, modifier: Modifier) {
    val height = dimensionResource(R.dimen.home_search_height)
    val shape = RoundedCornerShape(dimensionResource(R.dimen.home_search_radius))
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(AppDimens.SpaceMd),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .height(height)
                .bounceClick(onClick = onSearch)
                .softCard(shape)
                .padding(horizontal = AppDimens.SpaceLg),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.home_banner_gap)),
        ) {
            Icon(Icons.Outlined.Search, null, tint = JobspotColors.BrandText, modifier = Modifier.size(AppDimens.IconMd))
            Text(
                text = stringResource(R.string.home_search_hint),
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = textSize(R.dimen.text_title_small)),
                color = JobspotColors.Subtle,
            )
        }
        Box(
            modifier = Modifier
                .size(height)
                .bounceClick(onClick = onFilter)
                .shadow(dimensionResource(R.dimen.shadow_card), shape, ambientColor = JobspotColors.Orange, spotColor = JobspotColors.Orange)
                .background(JobspotColors.Orange, shape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Outlined.Tune,
                contentDescription = stringResource(R.string.home_filter),
                tint = JobspotColors.OnPrimary,
                modifier = Modifier.size(AppDimens.IconMd),
            )
        }
    }
}

/**
 * Quick-find tiles as in the Figma file: one tall tile on the left, two short ones on the
 * right, the same gap between all of them, and every tile's content centred.
 */
@Composable
private fun QuickFilters(
    dashboard: Dashboard,
    onRemote: () -> Unit,
    onFullTime: () -> Unit,
    onPartTime: () -> Unit,
) {
    val gap = dimensionResource(R.dimen.home_tiles_gap)
    Row(
        modifier = Modifier.fillMaxWidth().height(dimensionResource(R.dimen.home_tiles_height)),
        horizontalArrangement = Arrangement.spacedBy(gap),
    ) {
        Tile(colors = listOf(JobspotColors.TileRemote, JobspotColors.TileRemoteEnd), onClick = onRemote, modifier = Modifier.weight(1f).fillMaxHeight()) {
            Art(R.drawable.remote_art, dimensionResource(R.dimen.home_tile_art))
            Spacer(Modifier.height(dimensionResource(R.dimen.home_tile_art_gap)))
            TileCount(dashboard.remote)
            TileLabel(stringResource(R.string.home_remote))
        }
        Column(
            modifier = Modifier.weight(1f).fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(gap),
        ) {
            Tile(colors = listOf(JobspotColors.TileFullTime, JobspotColors.TileFullTimeEnd), onClick = onFullTime, modifier = Modifier.fillMaxWidth().weight(1f)) {
                TileCount(dashboard.fullTime)
                TileLabel(stringResource(R.string.employment_full_time))
            }
            Tile(colors = listOf(JobspotColors.TilePartTime, JobspotColors.TilePartTimeEnd), onClick = onPartTime, modifier = Modifier.fillMaxWidth().weight(1f)) {
                TileCount(dashboard.partTime)
                TileLabel(stringResource(R.string.employment_part_time))
            }
        }
    }
}

@Composable
private fun Tile(
    colors: List<Color>,
    onClick: () -> Unit,
    modifier: Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .bounceClick(onClick = onClick)
            .clip(RoundedCornerShape(dimensionResource(R.dimen.home_quick_tile_radius)))
            .background(Brush.linearGradient(colors))
            .padding(dimensionResource(R.dimen.home_tile_padding)),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
        content = content,
    )
}

@Composable
private fun TileCount(count: Int) {
    Text(
        text = count.compactCount(),
        style = MaterialTheme.typography.titleMedium.copy(
            fontWeight = FontWeight.Bold,
            fontSize = textSize(R.dimen.text_home_tile_count),
        ),
        color = JobspotColors.Ink,
    )
}

@Composable
private fun TileLabel(text: String) {
    Text(
        text = text,
        modifier = Modifier.padding(top = dimensionResource(R.dimen.home_tile_label_gap)),
        style = MaterialTheme.typography.bodyMedium.copy(fontSize = textSize(R.dimen.text_home_tile_label)),
        color = JobspotColors.Ink,
    )
}
