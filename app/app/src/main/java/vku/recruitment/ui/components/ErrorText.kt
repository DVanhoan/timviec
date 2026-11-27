package vku.recruitment.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import vku.recruitment.utils.UiText

/** Shows the ViewModel's error, if any, in the theme's error colour. */
@Composable
fun ErrorText(error: UiText?, modifier: Modifier = Modifier) {
    error ?: return
    Text(
        text = error.asString(),
        color = MaterialTheme.colorScheme.error,
        style = MaterialTheme.typography.bodyMedium,
        modifier = modifier,
    )
}
