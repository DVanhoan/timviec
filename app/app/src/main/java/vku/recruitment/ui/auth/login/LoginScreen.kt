package vku.recruitment.ui.auth.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel
import vku.recruitment.R
import vku.recruitment.ui.auth.AuthHeader
import vku.recruitment.ui.auth.AuthSwitchLine
import vku.recruitment.ui.auth.GoogleButton
import vku.recruitment.ui.auth.authBodyStyle
import vku.recruitment.ui.components.Action
import vku.recruitment.ui.components.ErrorText
import vku.recruitment.ui.components.Field
import vku.recruitment.ui.components.Screen
import vku.recruitment.ui.navigation.Routes
import vku.recruitment.ui.theme.AppDimens
import vku.recruitment.ui.theme.JobspotColors

@Composable
fun LoginScreen(
    vm: LoginViewModel = koinViewModel(),
    onNavigate: (String) -> Unit,
) {
    val loading by vm.loading.collectAsStateWithLifecycle()
    val error by vm.error.collectAsStateWithLifecycle()
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var remember by rememberSaveable { mutableStateOf(true) }
    val context = LocalContext.current
    val goHome = { onNavigate(Routes.HOME) }

    Screen("") {
        AuthHeader(
            title = stringResource(R.string.login_title),
            subtitle = stringResource(R.string.login_subtitle),
            topSpace = AppDimens.SpaceGiant,
            large = true,
        )
        Spacer(Modifier.height(AppDimens.SpaceXxl))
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
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = remember,
                    onCheckedChange = { remember = it },
                    colors = CheckboxDefaults.colors(
                        checkedColor = JobspotColors.Lavender,
                        checkmarkColor = JobspotColors.OnLavender,
                        uncheckedColor = JobspotColors.Subtle,
                    ),
                )
                Text(text = stringResource(R.string.login_remember), style = authBodyStyle(), color = JobspotColors.Muted)
            }
            TextButton(onClick = { onNavigate(Routes.FORGOT) }, contentPadding = PaddingValues()) {
                Text(
                    text = stringResource(R.string.login_forgot),
                    style = authBodyStyle().copy(fontWeight = FontWeight.SemiBold),
                    color = JobspotColors.BrandText,
                )
            }
        }
        ErrorText(error, Modifier.fillMaxWidth())
        Spacer(Modifier.height(AppDimens.SpaceSm))
        Action(text = stringResource(R.string.login_action), onClick = { vm.login(email, password, remember, goHome) }, enabled = !loading)
        GoogleButton(stringResource(R.string.login_google), enabled = !loading) { vm.loginWithGoogle(context, goHome) }
        Spacer(Modifier.height(AppDimens.SpaceXs))
        AuthSwitchLine(stringResource(R.string.login_no_account), stringResource(R.string.login_signup)) {
            onNavigate(Routes.SIGNUP)
        }
    }
}
