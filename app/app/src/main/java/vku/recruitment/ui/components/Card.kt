package vku.recruitment.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.dimensionResource
import vku.recruitment.R
import vku.recruitment.ui.theme.AppDimens
import vku.recruitment.ui.theme.JobspotColors

private const val AMBIENT_ALPHA = 0.10f
private const val SPOT_ALPHA = 0.16f

/**
 * The card look used across the app: a faintly brand-tinted shadow, a hairline border and
 * the surface colour (or [color]), clipped to [shape].
 */
@Composable
fun Modifier.softCard(shape: Shape, color: Color = JobspotColors.Surface): Modifier {
    val tint = JobspotColors.BrandEnd
    return this
        .shadow(
            elevation = dimensionResource(R.dimen.shadow_card),
            shape = shape,
            ambientColor = tint.copy(alpha = AMBIENT_ALPHA),
            spotColor = tint.copy(alpha = SPOT_ALPHA),
        )
        .clip(shape)
        .background(color)
        .border(AppDimens.Border, JobspotColors.Border, shape)
}
