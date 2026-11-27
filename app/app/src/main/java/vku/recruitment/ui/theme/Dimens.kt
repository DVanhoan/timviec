package vku.recruitment.ui.theme

import androidx.annotation.DimenRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import vku.recruitment.R

/**
 * Spacing and sizes from res/values/dimens.xml. Use these instead of writing `16.dp`
 * in a screen, so the whole app can be re-tuned from one file.
 */
object AppDimens {
    val SpaceXxs: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.space_xxs)
    val SpaceXs: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.space_xs)
    val SpaceSm: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.space_sm)
    val SpaceMd: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.space_md)
    val SpaceLg: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.space_lg)
    val SpaceXl: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.space_xl)
    val SpaceXxl: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.space_xxl)
    val SpaceXxxl: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.space_xxxl)
    val SpaceHuge: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.space_huge)
    val SpaceGiant: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.space_giant)

    val RadiusXs: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.radius_xs)
    val RadiusSm: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.radius_sm)
    val RadiusMd: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.radius_md)
    val RadiusLg: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.radius_lg)
    val RadiusCard: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.radius_card)
    val RadiusXl: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.radius_xl)
    val RadiusPill: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.radius_pill)

    val ButtonHeight: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.button_height)
    val ControlHeight: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.control_height)
    val IconSm: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.icon_sm)
    val IconMd: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.icon_md)
    val IconLg: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.icon_lg)
    val IconButton: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.icon_button)
    val AvatarSm: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.avatar_sm)
    val AvatarMd: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.avatar_md)
    val AvatarLg: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.avatar_lg)
    val AvatarXl: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.avatar_xl)
    val BottomBarHeight: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.bottom_bar_height)
    val Border: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.border)

    val ElevationNone: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.elevation_none)
    val ElevationSm: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.elevation_sm)
    val ElevationMd: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.elevation_md)
    val ElevationLg: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.elevation_lg)
}

/** Layout shorthands kept from the original design system. */
object Space {
    val Page: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.page_padding)
    val Gap: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.section_gap)
    val Small: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.item_gap)
    val Control: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.control_height)
    val Radius: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.radius_lg)
    val CardRadius: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.radius_card)
}

/**
 * Reads an `sp` dimension as a [TextUnit]. Android stores sp dimensions already scaled by
 * the user's font size, so divide by density × fontScale to get the declared number back.
 */
@Composable
@ReadOnlyComposable
fun textSize(@DimenRes id: Int): TextUnit {
    val resources = LocalContext.current.resources
    val scale = resources.displayMetrics.density * resources.configuration.fontScale
    return (resources.getDimension(id) / scale).sp
}
