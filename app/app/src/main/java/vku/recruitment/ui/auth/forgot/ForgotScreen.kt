package vku.recruitment.ui.auth.forgot

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel
import vku.recruitment.R
import vku.recruitment.ui.auth.AuthArt
import vku.recruitment.ui.auth.AuthHeader
import vku.recruitment.ui.components.Action
import vku.recruitment.ui.components.ErrorText
import vku.recruitment.ui.components.Field
import vku.recruitment.ui.components.Screen
import vku.recruitment.ui.navigation.Routes
import vku.recruitment.ui.theme.AppDimens

@Composable
fun ForgotScreen(
    vm: ForgotViewModel = koinViewModel(),
    onNavigate: (String) -> Unit,
) {
    val loading by vm.loading.collectAsStateWithLifecycle()
    val error by vm.error.collectAsStateWithLifecycle()
    var email by rememberSaveable { mutableStateOf("") }

    Screen("") {
        AuthHeader(stringResource(R.string.forgot_title), stringResource(R.string.forgot_subtitle), AppDimens.SpaceGiant)
        AuthArt(R.drawable.forgot_art, dimensionResource(R.dimen.auth_art_large), AppDimens.SpaceXxl)
        Field(
            label = stringResource(R.string.profile_email),
            value = email,
            onChange = { email = it },
            placeholder = stringResource(R.string.auth_email_hint),
            keyboard = KeyboardType.Email,
        )
        ErrorText(error)
        Spacer(Modifier.height(AppDimens.SpaceSm))
        Action(
            text = stringResource(R.string.forgot_action),
            onClick = { vm.requestReset(email) { address -> onNavigate(Routes.checkEmail(address)) } },
            enabled = !loading,
        )
        Action(text = stringResource(R.string.forgot_back_to_login), onClick = { onNavigate(Routes.LOGIN) }, secondary = true)
    }
}
