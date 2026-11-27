package vku.recruitment.ui.auth.welcome

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import vku.recruitment.R
import vku.recruitment.ui.components.Art
import vku.recruitment.ui.components.Screen
import vku.recruitment.ui.theme.AppDimens
import vku.recruitment.ui.theme.JobspotColors
import vku.recruitment.ui.theme.textSize

@Composable
fun WelcomeScreen(onGetStarted: () -> Unit) {
    val heroStyle = MaterialTheme.typography.headlineLarge.copy(
        fontSize = textSize(R.dimen.text_welcome_hero),
        lineHeight = textSize(R.dimen.line_welcome_hero),
    )
    Screen("") {
        Text(
            text = stringResource(R.string.welcome_brand),
            modifier = Modifier.align(Alignment.End).padding(top = AppDimens.SpaceSm),
            style = MaterialTheme.typography.titleLarge,
            color = JobspotColors.BrandText,
        )
        Spacer(Modifier.height(AppDimens.SpaceXxl))
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Art(R.drawable.welcome_art, dimensionResource(R.dimen.welcome_art))
        }
        Spacer(Modifier.height(AppDimens.SpaceXxl))
        Column(verticalArrangement = Arrangement.spacedBy(AppDimens.SpaceXs)) {
            Text(text = stringResource(R.string.welcome_line_1), style = heroStyle, color = JobspotColors.Ink)
            Text(
                text = stringResource(R.string.welcome_line_2),
                style = heroStyle.copy(textDecoration = TextDecoration.Underline),
                color = JobspotColors.Orange,
            )
            Text(text = stringResource(R.string.welcome_line_3), style = heroStyle, color = JobspotColors.Ink)
        }
        Spacer(Modifier.height(AppDimens.SpaceXs))
        Text(
            text = stringResource(R.string.welcome_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = JobspotColors.Muted,
        )
        Spacer(Modifier.height(AppDimens.SpaceLg))
        FilledIconButton(
            onClick = onGetStarted,
            modifier = Modifier.size(dimensionResource(R.dimen.welcome_button)).align(Alignment.End),
            shape = CircleShape,
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = JobspotColors.PrimaryDark,
                contentColor = JobspotColors.OnPrimary,
            ),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                contentDescription = stringResource(R.string.welcome_start),
                modifier = Modifier.size(dimensionResource(R.dimen.welcome_button_icon)),
            )
        }
    }
}
