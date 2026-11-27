package vku.recruitment.ui.auth.checkemail

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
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
import vku.recruitment.ui.theme.JobspotColors

@Composable
fun CheckEmailScreen(
    email: String,
    vm: CheckEmailViewModel = koinViewModel(),
    onNavigate: (String) -> Unit,
) {
    val loading by vm.loading.collectAsStateWithLifecycle()
    val error by vm.error.collectAsStateWithLifecycle()
    val codeResent by vm.codeResent.collectAsStateWithLifecycle()
    var code by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmation by rememberSaveable { mutableStateOf("") }
    val context = LocalContext.current
    val passwordHint = stringResource(R.string.auth_password_hint)

    Screen("") {
        AuthHeader(stringResource(R.string.check_email_title), stringResource(R.string.check_email_subtitle, email), dimensionResource(R.dimen.auth_top_space))
        AuthArt(R.drawable.email_art, dimensionResource(R.dimen.auth_art_medium), AppDimens.SpaceXl)
        Field(
            label = stringResource(R.string.check_email_code),
            value = code,
            onChange = { code = it },
            placeholder = stringResource(R.string.check_email_code_hint),
            keyboard = KeyboardType.Number,
        )
        Field(stringResource(R.string.password_new), password, { password = it }, passwordHint, password = true)
        Field(stringResource(R.string.check_email_confirm), confirmation, { confirmation = it }, passwordHint, password = true)
        ErrorText(error)
        if (codeResent) Text(stringResource(R.string.check_email_resent), color = JobspotColors.Green)
        Spacer(Modifier.height(AppDimens.SpaceSm))
        Action(
            text = stringResource(R.string.check_email_action),
            onClick = { vm.resetPassword(email, code, password, confirmation) { onNavigate(Routes.PASSWORD_SUCCESS) } },
            enabled = !loading,
        )
        Action(
            text = stringResource(R.string.check_email_open_mail),
            onClick = {
                val mail = Intent(Intent.ACTION_MAIN)
                    .addCategory(Intent.CATEGORY_APP_EMAIL)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(mail)
            },
            secondary = true,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = stringResource(R.string.check_email_not_received), style = MaterialTheme.typography.bodyMedium, color = JobspotColors.Muted)
            TextButton(onClick = { vm.resendCode(email) }, contentPadding = PaddingValues()) {
                Text(
                    text = stringResource(R.string.check_email_resend),
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = JobspotColors.Orange,
                )
            }
        }
    }
}
