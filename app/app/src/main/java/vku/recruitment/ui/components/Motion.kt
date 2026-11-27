package vku.recruitment.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.semantics.Role
import vku.recruitment.R

private const val PRESSED_SCALE = 0.96f
private const val APPEAR_MILLIS = 420
private const val STAGGER_MILLIS = 60
private const val MAX_STAGGER = 8

/** Clickable that sinks a little while pressed and springs back, like a physical button. */
fun Modifier.bounceClick(
    enabled: Boolean = true,
    role: Role = Role.Button,
    onClick: () -> Unit,
): Modifier = composed {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) PRESSED_SCALE else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "press",
    )
    graphicsLayer {
        scaleX = scale
        scaleY = scale
    }.clickable(source, LocalIndication.current, enabled = enabled, role = role, onClick = onClick)
}

/**
 * Fades and slides the element up into place the first time it is shown. [index] staggers
 * items of a list. Skipped in previews and snapshot tests so they show the final layout.
 */
fun Modifier.appearIn(index: Int = 0): Modifier = composed {
    if (LocalInspectionMode.current) return@composed this
    var shown by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) { shown = true }
    val progress by animateFloatAsState(
        targetValue = if (shown) 1f else 0f,
        animationSpec = tween(
            durationMillis = APPEAR_MILLIS,
            delayMillis = index.coerceAtMost(MAX_STAGGER) * STAGGER_MILLIS,
            easing = FastOutSlowInEasing,
        ),
        label = "appear",
    )
    val offset = with(LocalDensity.current) { dimensionResource(R.dimen.appear_offset).toPx() }
    graphicsLayer {
        alpha = progress
        translationY = (1f - progress) * offset
    }
}
