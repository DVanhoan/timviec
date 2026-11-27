package vku.recruitment.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import vku.recruitment.R
import vku.recruitment.ui.theme.AppDimens
import vku.recruitment.ui.theme.JobspotColors
import vku.recruitment.ui.theme.textSize

private const val DISABLED_ALPHA = 0.5f
private const val SHADOW_ALPHA = 0.45f

/**
 * Full-width button. Primary is the brand gradient with a soft coloured glow underneath;
 * [secondary] is a flat lavender tint. Both sink a little when pressed.
 */
@Composable
fun Action(
    text: String,
    onClick: () -> Unit,
    secondary: Boolean = false,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(dimensionResource(R.dimen.button_radius))
    val content = if (secondary) JobspotColors.OnLavender else JobspotColors.OnPrimary
    val fill = if (secondary) {
        Modifier.background(JobspotColors.Lavender)
    } else {
        Modifier.background(Brush.horizontalGradient(listOf(JobspotColors.BrandStart, JobspotColors.BrandEnd)))
    }
    val glow = if (secondary || !enabled) Modifier else Modifier.shadow(
        elevation = dimensionResource(R.dimen.shadow_button),
        shape = shape,
        ambientColor = JobspotColors.BrandEnd.copy(alpha = SHADOW_ALPHA),
        spotColor = JobspotColors.BrandEnd.copy(alpha = SHADOW_ALPHA),
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(AppDimens.ButtonHeight)
            .bounceClick(enabled = enabled, onClick = onClick)
            .alpha(if (enabled) 1f else DISABLED_ALPHA)
            .then(glow)
            .clip(shape)
            .then(fill)
            .padding(horizontal = AppDimens.SpaceLg),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text.uppercase(),
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = textSize(R.dimen.letter_spacing_action),
            ),
            color = content,
            textAlign = TextAlign.Center,
        )
    }
}
