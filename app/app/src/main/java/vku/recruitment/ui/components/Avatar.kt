package vku.recruitment.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import vku.recruitment.R
import vku.recruitment.ui.theme.JobspotColors
import vku.recruitment.ui.theme.textSize

/** Circle with the first letter of [name]; the letter grows with the circle. */
@Composable
fun Avatar(name: String, size: Dp = dimensionResource(R.dimen.avatar_default)) {
    val initial = name.trim().take(1).uppercase().ifBlank { stringResource(R.string.avatar_fallback) }
    val letterSize = when {
        size >= dimensionResource(R.dimen.avatar_large_from) -> R.dimen.text_avatar_large
        size >= dimensionResource(R.dimen.avatar_default) -> R.dimen.text_avatar_medium
        else -> R.dimen.text_avatar_small
    }
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(JobspotColors.Lavender),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = initial,
            style = MaterialTheme.typography.titleMedium.copy(fontSize = textSize(letterSize)),
            color = JobspotColors.OnLavender,
        )
    }
}
