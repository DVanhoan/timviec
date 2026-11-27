package vku.recruitment.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.dimensionResource
import vku.recruitment.R
import vku.recruitment.ui.theme.AppDimens
import vku.recruitment.ui.theme.JobspotColors
import vku.recruitment.ui.theme.textSize

/** Card row: optional round icon, title, value underneath, and an action icon on the right. */
@Composable
fun SettingRow(
    title: String,
    value: String = "",
    icon: ImageVector = Icons.Outlined.ChevronRight,
    leadingIcon: ImageVector? = null,
    onClick: () -> Unit,
) {
    val iconSize = dimensionResource(R.dimen.icon_small)
    Panel(onClick = onClick) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppDimens.SpaceLg),
        ) {
            if (leadingIcon != null) {
                Surface(
                    shape = CircleShape,
                    color = JobspotColors.OrangeLight,
                    modifier = Modifier.size(dimensionResource(R.dimen.setting_icon_background)),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(leadingIcon, contentDescription = null, tint = JobspotColors.Orange, modifier = Modifier.size(iconSize))
                    }
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(AppDimens.SpaceXs)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = textSize(R.dimen.text_body_large)),
                    color = JobspotColors.Ink,
                )
                if (value.isNotBlank()) {
                    Text(text = value, style = MaterialTheme.typography.bodyMedium, color = JobspotColors.Muted)
                }
            }
            Icon(icon, contentDescription = null, tint = JobspotColors.Orange, modifier = Modifier.size(iconSize))
        }
    }
}
