package vku.recruitment.ui.theme

import androidx.annotation.DimenRes
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import vku.recruitment.R

val DmSans =
    FontFamily(
        Font(R.font.dm_sans_regular, FontWeight.Normal),
        Font(R.font.dm_sans_medium, FontWeight.Medium),
        Font(R.font.dm_sans_bold, FontWeight.Bold),
    )

/**
 * Type scale from res/values/dimens.xml (text_* and line_*). Colours come from the current
 * theme, so text stays readable in dark mode. Components that draw text on a coloured
 * background (buttons) must set their own colour; see components/Action.kt.
 */
@Composable
fun appTypography(colors: AppColors): Typography {
    @Composable
    fun style(
        weight: FontWeight,
        @DimenRes size: Int,
        @DimenRes line: Int?,
        color: Color,
    ): TextStyle {
        val lineHeight: TextUnit = line?.let { textSize(it) } ?: TextUnit.Unspecified
        return TextStyle(
            fontFamily = DmSans,
            fontWeight = weight,
            fontSize = textSize(size),
            lineHeight = lineHeight,
            color = color,
        )
    }
    return Typography(
        headlineLarge = style(FontWeight.Bold, R.dimen.text_headline_large, R.dimen.line_headline_large, colors.ink),
        headlineMedium = style(FontWeight.Bold, R.dimen.text_headline_medium, R.dimen.line_headline_medium, colors.ink),
        headlineSmall = style(FontWeight.Bold, R.dimen.text_headline_small, R.dimen.line_headline_small, colors.ink),
        titleLarge = style(FontWeight.Bold, R.dimen.text_title_large, R.dimen.line_title_large, colors.ink),
        titleMedium = style(FontWeight.Bold, R.dimen.text_title_medium, R.dimen.line_title_medium, colors.ink),
        titleSmall = style(FontWeight.Bold, R.dimen.text_title_small, R.dimen.line_title_small, colors.ink),
        bodyLarge = style(FontWeight.Normal, R.dimen.text_body_large, R.dimen.line_body_large, colors.muted),
        bodyMedium = style(FontWeight.Normal, R.dimen.text_body_medium, R.dimen.line_body_medium, colors.muted),
        bodySmall = style(FontWeight.Normal, R.dimen.text_body_small, R.dimen.line_body_small, colors.subtle),
        labelLarge = style(FontWeight.Bold, R.dimen.text_label_large, null, colors.ink),
        labelMedium = style(FontWeight.Medium, R.dimen.text_label_medium, null, colors.ink),
        labelSmall = style(FontWeight.Medium, R.dimen.text_label_small, null, colors.subtle),
    )
}
