package vku.recruitment.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import vku.recruitment.R

/**
 * Decorative illustration (no content description), [width] wide with the image's own
 * proportions. The aspect ratio matters: without it the height stays at the bitmap's
 * natural size and the image cannot grow past it.
 */
@Composable
fun Art(@DrawableRes id: Int, width: Dp = dimensionResource(R.dimen.art_default_width)) {
    val painter = painterResource(id)
    val size = painter.intrinsicSize
    val ratio = if (size.isSpecified && size.height > 0f) size.width / size.height else 1f
    Image(
        painter,
        null,
        Modifier
            .width(width)
            .heightIn(max = dimensionResource(R.dimen.art_max_height))
            .aspectRatio(ratio),
        contentScale = ContentScale.Fit,
    )
}
