package vku.recruitment.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PeopleOutline
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import kotlinx.coroutines.launch
import vku.recruitment.R
import vku.recruitment.ui.components.bounceClick
import vku.recruitment.ui.components.softCard
import vku.recruitment.ui.theme.AppDimens
import vku.recruitment.ui.theme.JobspotColors
import kotlin.math.abs
import kotlin.math.roundToInt

private const val CREATE_SHADOW_ALPHA = 0.5f
private const val SLOTS = 5
private const val CREATE_SLOT = 2
private const val DROP_DAMPING = 0.62f
private const val DROP_STIFFNESS = 320f
/** How much the drop stretches per slot/second of speed, and the most it may stretch. */
private const val STRETCH_PER_SPEED = 0.06f
private const val MAX_STRETCH = 0.35f
private const val RIM_ALPHA = 0.7f

private data class Tab(
    val route: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector,
    @StringRes val label: Int,
    val slot: Int,
)

private val tabs = listOf(
    Tab(Routes.HOME, Icons.Outlined.Home, Icons.Filled.Home, R.string.nav_home, 0),
    Tab(Routes.COMMUNITY, Icons.Outlined.PeopleOutline, Icons.Filled.People, R.string.nav_community, 1),
    Tab(Routes.MESSAGES, Icons.Outlined.ChatBubbleOutline, Icons.Filled.ChatBubble, R.string.nav_messages, 3),
    Tab(Routes.PROFILE, Icons.Outlined.Person, Icons.Filled.Person, R.string.profile_title, 4),
)

/**
 * Where the drop is, in slots (0..4). Shared by every tab screen's bar, so when the screen
 * changes the new bar carries on from where the old drop was and the drop slides across.
 */
@Stable
class BottomBarState {
    internal val position = Animatable(-1f)
}

@Composable
fun rememberBottomBarState(): BottomBarState = remember { BottomBarState() }

/**
 * Floating bottom navigation with a liquid "drop" behind the selected tab. Tapping a tab
 * sends the drop sliding over (it stretches while it moves); the drop can also be dragged
 * along the bar and snaps to the nearest tab when let go. The "create" button sits in the
 * middle slot and the drop passes behind it.
 */
@Composable
fun BottomBar(
    current: String?,
    onNavigate: (String) -> Unit,
    onCreate: () -> Unit,
    state: BottomBarState = rememberBottomBarState(),
) {
    val shape = RoundedCornerShape(dimensionResource(R.dimen.bottom_bar_radius))
    val scope = rememberCoroutineScope()
    val selectedSlot = tabs.firstOrNull { it.route == current }?.slot
    val position = state.position
    val dropSpring = spring<Float>(dampingRatio = DROP_DAMPING, stiffness = DROP_STIFFNESS)

    LaunchedEffect(selectedSlot) {
        val target = selectedSlot?.toFloat() ?: return@LaunchedEffect
        if (position.value < 0f) position.snapTo(target) else position.animateTo(target, dropSpring)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(
                start = dimensionResource(R.dimen.bottom_bar_margin),
                end = dimensionResource(R.dimen.bottom_bar_margin),
                bottom = dimensionResource(R.dimen.bottom_bar_margin_bottom),
            )
            .softCard(shape)
            .height(AppDimens.BottomBarHeight)
            .padding(AppDimens.SpaceXs),
    ) {
        val slotWidth = maxWidth / SLOTS
        val slotPx = with(LocalDensity.current) { slotWidth.toPx() }

        // The drop, drawn first so the tabs and the create button sit on top of it.
        if (position.value >= 0f) {
            val speed = abs(position.velocity)
            val stretch = (speed * STRETCH_PER_SPEED).coerceAtMost(MAX_STRETCH)
            Drop(
                modifier = Modifier
                    .offset { IntOffset((position.value * slotPx).roundToInt(), 0) }
                    .size(slotWidth, maxHeight)
                    .graphicsLayer {
                        scaleX = 1f + stretch
                        scaleY = 1f - stretch / 2f
                    },
            )
        }

        Row(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(slotPx) {
                    detectHorizontalDragGestures(
                        onHorizontalDrag = { change, dx ->
                            change.consume()
                            scope.launch {
                                position.snapTo((position.value + dx / slotPx).coerceIn(0f, (SLOTS - 1).toFloat()))
                            }
                        },
                        onDragEnd = {
                            val nearest = tabs.minBy { abs(it.slot - position.value) }
                            scope.launch { position.animateTo(nearest.slot.toFloat(), dropSpring) }
                            if (nearest.route != current) onNavigate(nearest.route)
                        },
                    )
                },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            for (slot in 0 until SLOTS) {
                val tab = tabs.firstOrNull { it.slot == slot }
                if (tab == null) {
                    Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { CreateButton(onCreate) }
                } else {
                    // 1 when the drop sits right on this tab, 0 once it is a slot or more away.
                    val near = (1f - abs(position.value - slot)).coerceIn(0f, 1f)
                    TabButton(tab, near, onNavigate, Modifier.weight(1f))
                }
            }
        }
    }
}

/** The liquid drop: a soft lavender gradient with a faint bright rim. */
@Composable
private fun Drop(modifier: Modifier) {
    val dropShape = RoundedCornerShape(dimensionResource(R.dimen.bottom_drop_radius))
    Box(
        modifier
            .padding(horizontal = dimensionResource(R.dimen.bottom_drop_inset))
            .clip(dropShape)
            .background(Brush.verticalGradient(listOf(JobspotColors.LavenderLight, JobspotColors.Lavender)))
            .border(AppDimens.Border, JobspotColors.OnPrimary.copy(alpha = RIM_ALPHA / 3), dropShape)
    )
}

@Composable
private fun CreateButton(onCreate: () -> Unit) {
    val size = dimensionResource(R.dimen.bottom_create_size)
    Box(
        modifier = Modifier
            .size(size)
            .bounceClick(onClick = onCreate)
            .shadow(
                elevation = dimensionResource(R.dimen.shadow_button),
                shape = CircleShape,
                ambientColor = JobspotColors.BrandEnd.copy(alpha = CREATE_SHADOW_ALPHA),
                spotColor = JobspotColors.BrandEnd.copy(alpha = CREATE_SHADOW_ALPHA),
            )
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(JobspotColors.BrandStart, JobspotColors.BrandEnd))),
        contentAlignment = Alignment.Center,
    ) {
        Icon(Icons.Outlined.Add, stringResource(R.string.nav_create), Modifier.size(AppDimens.IconLg), tint = JobspotColors.OnPrimary)
    }
}

/** One tab: icon over its name, coloured by how close the drop is ([near] 0..1). */
@Composable
private fun TabButton(tab: Tab, near: Float, onNavigate: (String) -> Unit, modifier: Modifier) {
    val tint = lerp(JobspotColors.Subtle, JobspotColors.BrandText, near)
    val selected = near > 0.5f
    Column(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(dimensionResource(R.dimen.bottom_drop_radius)))
            .bounceClick { onNavigate(tab.route) },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = if (selected) tab.selectedIcon else tab.icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(AppDimens.IconMd),
        )
        Spacer(Modifier.height(AppDimens.SpaceXxs))
        Text(
            text = stringResource(tab.label),
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            ),
            color = tint,
            maxLines = 1,
        )
    }
}
