package vku.recruitment.ui.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.foundation.layout.PaddingValues
import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import vku.recruitment.R
import vku.recruitment.ui.components.Art
import vku.recruitment.ui.theme.AppDimens
import vku.recruitment.ui.theme.JobspotColors
import vku.recruitment.ui.theme.textSize

/** Big centred title and subtitle at the top of the auth screens. */
@Composable
fun AuthHeader(title: String, subtitle: String, topSpace: Dp, large: Boolean = false) {
    Spacer(Modifier.height(topSpace))
    Text(
        text = title,
        modifier = Modifier.fillMaxWidth(),
        style = MaterialTheme.typography.headlineLarge.let {
            if (large) it.copy(fontSize = textSize(R.dimen.text_auth_title)) else it
        },
        color = JobspotColors.BrandText,
        textAlign = TextAlign.Center,
    )
    Spacer(Modifier.height(AppDimens.SpaceSm))
    Text(
        text = subtitle,
        modifier = Modifier.fillMaxWidth(),
        textAlign = TextAlign.Center,
        style = if (large) authBodyStyle() else MaterialTheme.typography.bodyMedium,
        color = JobspotColors.Muted,
    )
}

/** Centred illustration with vertical breathing room. */
@Composable
fun AuthArt(@DrawableRes art: Int, size: Dp, vertical: Dp) {
    Box(modifier = Modifier.fillMaxWidth().padding(vertical = vertical), contentAlignment = Alignment.Center) {
        Art(art, size)
    }
}

@Composable
fun authBodyStyle() = MaterialTheme.typography.bodyMedium.copy(
    fontSize = textSize(R.dimen.text_title_small),
    lineHeight = textSize(R.dimen.line_title_small),
)

/** "Sign in with Google" button. */
@Composable
fun GoogleButton(text: String, enabled: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth().height(AppDimens.ButtonHeight),
        shape = RoundedCornerShape(AppDimens.RadiusSm),
        colors = ButtonDefaults.buttonColors(containerColor = JobspotColors.Lavender, contentColor = JobspotColors.OnLavender),
    ) {
        Image(
            painter = painterResource(R.drawable.google_mark),
            contentDescription = null,
            modifier = Modifier.size(dimensionResource(R.dimen.icon_small)).padding(end = AppDimens.SpaceSm),
        )
        Text(
            text = text,
            color = JobspotColors.OnLavender,
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = textSize(R.dimen.text_title_small),
                letterSpacing = textSize(R.dimen.letter_spacing_google),
            ),
        )
    }
}

/** "No account yet? Sign up" style line. */
@Composable
fun AuthSwitchLine(question: String, action: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = question, style = authBodyStyle(), color = JobspotColors.Muted)
        TextButton(onClick = onClick, contentPadding = PaddingValues()) {
            Text(text = action, style = authBodyStyle().copy(fontWeight = FontWeight.Bold), color = JobspotColors.Orange)
        }
    }
}
