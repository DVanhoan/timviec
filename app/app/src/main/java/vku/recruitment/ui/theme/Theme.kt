package vku.recruitment.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

/**
 * App theme. Colours, sizes and the type scale are all read from resources
 * (colors.xml, dimens.xml); [isDark] follows the switch in Settings.
 */
@Composable
fun JobspotTheme(isDark: Boolean = false, content: @Composable () -> Unit) {
    val colors = appColors(isDark)
    CompositionLocalProvider(
        LocalAppColors provides colors,
        LocalInterviewRoomColors provides interviewRoomColors(),
    ) {
        MaterialTheme(
            colorScheme = colors.toColorScheme(),
            typography = appTypography(colors),
            content = content,
        )
    }
}
