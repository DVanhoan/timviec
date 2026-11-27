package vku.recruitment.ui.auth.passwordsuccess

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import vku.recruitment.R
import vku.recruitment.ui.auth.AuthArt
import vku.recruitment.ui.auth.AuthHeader
import vku.recruitment.ui.components.Action
import vku.recruitment.ui.components.Screen
import vku.recruitment.ui.navigation.Routes

@Composable
fun PasswordSuccessScreen(onNavigate: (String) -> Unit = {}) {
    Screen("") {
        AuthHeader(
            stringResource(R.string.password_success_title),
            stringResource(R.string.password_success_subtitle),
            dimensionResource(R.dimen.auth_top_space_large),
        )
        AuthArt(R.drawable.password_success_art, dimensionResource(R.dimen.auth_art_large), dimensionResource(R.dimen.auth_top_space))
        Action(text = stringResource(R.string.password_success_continue), onClick = { onNavigate(Routes.LOGIN) })
    }
}
