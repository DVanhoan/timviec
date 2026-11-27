package vku.recruitment.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import vku.recruitment.R

/**
 * Semantic colours of the app. Values come from res/values/colors.xml (light_* / dark_*);
 * nothing is hard-coded in Kotlin. Read them through [JobspotColors] inside composables.
 */
@Immutable
data class AppColors(
    val primary: Color,
    val primaryDark: Color,
    val onPrimary: Color,
    val lavender: Color,
    val lavenderLight: Color,
    /** Text and icons drawn on Lavender / LavenderLight surfaces. */
    val onLavender: Color,
    /** Brand-coloured text (headings, links) on the page background. */
    val brandText: Color,
    val orange: Color,
    val orangeLight: Color,
    val ink: Color,
    val muted: Color,
    val subtle: Color,
    val background: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val border: Color,
    val cyan: Color,
    val peach: Color,
    val lilac: Color,
    val green: Color,
    val red: Color,
    val navyGradientStart: Color,
    val navyGradientEnd: Color,
    val sliderTrack: Color,
    /** Home quick-find tiles (remote / full time / part time), as in the Figma file. */
    val tileRemote: Color,
    val tileFullTime: Color,
    val tilePartTime: Color,
    /** Brand gradient (primary buttons, highlights) and the soft glows behind every page. */
    val brandStart: Color,
    val brandEnd: Color,
    val glowViolet: Color,
    val glowOrange: Color,
    val glowCyan: Color,
    val tileRemoteEnd: Color,
    val tileFullTimeEnd: Color,
    val tilePartTimeEnd: Color,
    val isDark: Boolean,
)

/** Colours of the interview room, which stays dark in both themes. */
@Immutable
data class InterviewRoomColors(
    val background: Color,
    val card: Color,
    val panel: Color,
    val accent: Color,
    val exit: Color,
)

val LocalAppColors = staticCompositionLocalOf<AppColors> { error("Wrap the UI in JobspotTheme") }
val LocalInterviewRoomColors = staticCompositionLocalOf<InterviewRoomColors> { error("Wrap the UI in JobspotTheme") }

@Composable
@ReadOnlyComposable
fun appColors(dark: Boolean): AppColors =
    if (dark) {
        AppColors(
            primary = colorResource(R.color.dark_primary),
            primaryDark = colorResource(R.color.dark_primary_dark),
            onPrimary = colorResource(R.color.dark_on_primary),
            lavender = colorResource(R.color.dark_lavender),
            lavenderLight = colorResource(R.color.dark_lavender_light),
            onLavender = colorResource(R.color.dark_on_lavender),
            brandText = colorResource(R.color.dark_brand_text),
            orange = colorResource(R.color.dark_orange),
            orangeLight = colorResource(R.color.dark_orange_light),
            ink = colorResource(R.color.dark_ink),
            muted = colorResource(R.color.dark_muted),
            subtle = colorResource(R.color.dark_subtle),
            background = colorResource(R.color.dark_background),
            surface = colorResource(R.color.dark_surface),
            surfaceVariant = colorResource(R.color.dark_surface_variant),
            border = colorResource(R.color.dark_border),
            cyan = colorResource(R.color.dark_cyan),
            peach = colorResource(R.color.dark_peach),
            lilac = colorResource(R.color.dark_lilac),
            green = colorResource(R.color.dark_green),
            red = colorResource(R.color.dark_red),
            navyGradientStart = colorResource(R.color.dark_navy_gradient_start),
            navyGradientEnd = colorResource(R.color.dark_navy_gradient_end),
            sliderTrack = colorResource(R.color.dark_slider_track),
            tileRemote = colorResource(R.color.dark_tile_remote),
            tileFullTime = colorResource(R.color.dark_tile_full_time),
            tilePartTime = colorResource(R.color.dark_tile_part_time),
            brandStart = colorResource(R.color.dark_brand_start),
            brandEnd = colorResource(R.color.dark_brand_end),
            glowViolet = colorResource(R.color.dark_glow_violet),
            glowOrange = colorResource(R.color.dark_glow_orange),
            glowCyan = colorResource(R.color.dark_glow_cyan),
            tileRemoteEnd = colorResource(R.color.dark_tile_remote_end),
            tileFullTimeEnd = colorResource(R.color.dark_tile_full_time_end),
            tilePartTimeEnd = colorResource(R.color.dark_tile_part_time_end),
            isDark = true,
        )
    } else {
        AppColors(
            primary = colorResource(R.color.light_primary),
            primaryDark = colorResource(R.color.light_primary_dark),
            onPrimary = colorResource(R.color.light_on_primary),
            lavender = colorResource(R.color.light_lavender),
            lavenderLight = colorResource(R.color.light_lavender_light),
            onLavender = colorResource(R.color.light_on_lavender),
            brandText = colorResource(R.color.light_brand_text),
            orange = colorResource(R.color.light_orange),
            orangeLight = colorResource(R.color.light_orange_light),
            ink = colorResource(R.color.light_ink),
            muted = colorResource(R.color.light_muted),
            subtle = colorResource(R.color.light_subtle),
            background = colorResource(R.color.light_background),
            surface = colorResource(R.color.light_surface),
            surfaceVariant = colorResource(R.color.light_surface_variant),
            border = colorResource(R.color.light_border),
            cyan = colorResource(R.color.light_cyan),
            peach = colorResource(R.color.light_peach),
            lilac = colorResource(R.color.light_lilac),
            green = colorResource(R.color.light_green),
            red = colorResource(R.color.light_red),
            navyGradientStart = colorResource(R.color.light_navy_gradient_start),
            navyGradientEnd = colorResource(R.color.light_navy_gradient_end),
            sliderTrack = colorResource(R.color.light_slider_track),
            tileRemote = colorResource(R.color.light_tile_remote),
            tileFullTime = colorResource(R.color.light_tile_full_time),
            tilePartTime = colorResource(R.color.light_tile_part_time),
            brandStart = colorResource(R.color.light_brand_start),
            brandEnd = colorResource(R.color.light_brand_end),
            glowViolet = colorResource(R.color.light_glow_violet),
            glowOrange = colorResource(R.color.light_glow_orange),
            glowCyan = colorResource(R.color.light_glow_cyan),
            tileRemoteEnd = colorResource(R.color.light_tile_remote_end),
            tileFullTimeEnd = colorResource(R.color.light_tile_full_time_end),
            tilePartTimeEnd = colorResource(R.color.light_tile_part_time_end),
            isDark = false,
        )
    }

@Composable
@ReadOnlyComposable
fun interviewRoomColors(): InterviewRoomColors =
    InterviewRoomColors(
        background = colorResource(R.color.interview_room_background),
        card = colorResource(R.color.interview_room_card),
        panel = colorResource(R.color.interview_room_panel),
        accent = colorResource(R.color.interview_room_accent),
        exit = colorResource(R.color.interview_room_exit),
    )

/** Material colour scheme built from the same resource palette. */
fun AppColors.toColorScheme(): ColorScheme =
    if (isDark) {
        darkColorScheme(
            primary = lilac,
            onPrimary = navyGradientStart,
            secondary = lavender,
            onSecondary = onPrimary,
            tertiary = orange,
            background = background,
            surface = surface,
            onBackground = ink,
            onSurface = ink,
            surfaceVariant = surfaceVariant,
            onSurfaceVariant = muted,
            outline = border,
            error = red,
        )
    } else {
        lightColorScheme(
            primary = primary,
            onPrimary = onPrimary,
            secondary = lavender,
            onSecondary = primary,
            tertiary = orange,
            background = background,
            surface = surface,
            onBackground = ink,
            onSurface = ink,
            surfaceVariant = surfaceVariant,
            onSurfaceVariant = muted,
            outline = border,
            error = red,
        )
    }

/**
 * Shorthand used across the screens: `JobspotColors.Ink`. Each value is read from the
 * current theme, so it follows the dark-mode switch.
 */
object JobspotColors {
    val Primary: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.primary
    val PrimaryDark: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.primaryDark
    val OnPrimary: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.onPrimary
    val Lavender: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.lavender
    val LavenderLight: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.lavenderLight
    val OnLavender: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.onLavender
    val BrandText: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.brandText
    val BrandStart: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.brandStart
    val BrandEnd: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.brandEnd
    val GlowViolet: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.glowViolet
    val GlowOrange: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.glowOrange
    val GlowCyan: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.glowCyan
    val TileRemoteEnd: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.tileRemoteEnd
    val TileFullTimeEnd: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.tileFullTimeEnd
    val TilePartTimeEnd: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.tilePartTimeEnd
    val Orange: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.orange
    val OrangeLight: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.orangeLight
    val Ink: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.ink
    val Muted: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.muted
    val Subtle: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.subtle
    val Background: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.background
    val Surface: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.surface
    val Border: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.border
    val Cyan: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.cyan
    val Peach: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.peach
    val Lilac: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.lilac
    val Green: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.green
    val Red: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.red
    val NavyGradStart: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.navyGradientStart
    val NavyGradEnd: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.navyGradientEnd
    val SliderTrack: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.sliderTrack
    val TileRemote: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.tileRemote
    val TileFullTime: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.tileFullTime
    val TilePartTime: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.tilePartTime
}
