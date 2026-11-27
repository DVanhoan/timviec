package vku.recruitment.ui.auth.signup

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel
import vku.recruitment.R
import vku.recruitment.ui.auth.AuthHeader
import vku.recruitment.ui.auth.AuthSwitchLine
import vku.recruitment.ui.auth.GoogleButton
import vku.recruitment.ui.components.Action
import vku.recruitment.ui.components.ErrorText
import vku.recruitment.ui.components.Field
import vku.recruitment.ui.components.Screen
import vku.recruitment.ui.navigation.Routes
import vku.recruitment.ui.theme.AppDimens

@Composable
fun SignupScreen(
    vm: SignupViewModel = koinViewModel(),
    onNavigate: (String) -> Unit,
) {
    val loading by vm.loading.collectAsStateWithLifecycle()
    val error by vm.error.collectAsStateWithLifecycle()
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    val context = LocalContext.current
    val goHome = { onNavigate(Routes.HOME) }

    Screen("") {
        AuthHeader(
            title = stringResource(R.string.signup_title),
            subtitle = stringResource(R.string.signup_subtitle),
            topSpace = AppDimens.SpaceHuge,
            large = true,
        )
        Spacer(Modifier.height(dimensionResource(R.dimen.search_header_padding_v)))
        Field(
            label = stringResource(R.string.profile_name),
            value = name,
            onChange = { name = it },
            placeholder = stringResource(R.string.signup_name_hint),
        )
        Field(
            label = stringResource(R.string.profile_email),
            value = email,
            onChange = { email = it },
            placeholder = stringResource(R.string.auth_email_hint),
            keyboard = KeyboardType.Email,
        )
        Field(
            label = stringResource(R.string.auth_password),
            value = password,
            onChange = { password = it },
            placeholder = stringResource(R.string.auth_password_hint),
            password = true,
        )
        ErrorText(error, Modifier.fillMaxWidth())
        Spacer(Modifier.height(AppDimens.SpaceSm))
        Action(text = stringResource(R.string.signup_action), onClick = { vm.signup(name, email, password, goHome) }, enabled = !loading)
        GoogleButton(stringResource(R.string.signup_google), enabled = !loading) { vm.signupWithGoogle(context, goHome) }
        Spacer(Modifier.height(AppDimens.SpaceXs))
        AuthSwitchLine(stringResource(R.string.signup_have_account), stringResource(R.string.signup_login)) {
            onNavigate(Routes.LOGIN)
        }
    }
}
