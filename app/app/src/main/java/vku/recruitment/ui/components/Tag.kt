package vku.recruitment.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.text.font.FontWeight
import vku.recruitment.R
import vku.recruitment.ui.theme.AppDimens
import vku.recruitment.ui.theme.JobspotColors
import vku.recruitment.ui.theme.textSize

/** Small rounded label; orange when [selected]. Clickable when [onClick] is given. */
@Composable
fun Tag(text: String, selected: Boolean = false, onClick: (() -> Unit)? = null) {
    Surface(
        color = if (selected) JobspotColors.Orange else MaterialTheme.colorScheme.surface,
        border = if (selected) null else BorderStroke(AppDimens.Border, JobspotColors.Border),
        contentColor = if (selected) JobspotColors.OnPrimary else JobspotColors.Muted,
        shape = RoundedCornerShape(AppDimens.RadiusSm),
        modifier = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier,
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(
                horizontal = dimensionResource(R.dimen.tag_padding_h),
                vertical = dimensionResource(R.dimen.tag_padding_v),
            ),
            style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                fontSize = textSize(R.dimen.text_tag),
            ),
            color = if (selected) JobspotColors.OnPrimary else JobspotColors.Muted,
        )
    }
}
