package vku.recruitment.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalInspectionMode
import vku.recruitment.ui.theme.JobspotColors

private const val DRIFT_MILLIS = 9000

/**
 * The page background: the theme background with three large, very soft colour glows
 * (violet top-left, orange top-right, cyan lower down) that drift slowly.
 */
@Composable
fun AuroraBackground(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    val violet = JobspotColors.GlowViolet
    val orange = JobspotColors.GlowOrange
    val cyan = JobspotColors.GlowCyan
    val drift = if (LocalInspectionMode.current) {
        0.5f
    } else {
        val transition = rememberInfiniteTransition(label = "aurora")
        val value by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(DRIFT_MILLIS, easing = LinearEasing), RepeatMode.Reverse),
            label = "drift",
        )
        value
    }
    Box(
        modifier
            .background(JobspotColors.Background)
            .drawBehind {
                val w = size.width
                val h = size.height
                glow(violet, Offset(w * (0.05f + 0.15f * drift), h * 0.04f), w * 0.95f)
                glow(orange, Offset(w * (1.0f - 0.1f * drift), h * (0.10f + 0.05f * drift)), w * 0.75f)
                glow(cyan, Offset(w * (0.15f + 0.2f * drift), h * 0.62f), w * 0.85f)
            },
        content = content,
    )
}

private fun DrawScope.glow(color: Color, center: Offset, radius: Float) =
    drawCircle(Brush.radialGradient(listOf(color, color.copy(alpha = 0f)), center, radius), radius, center)
