package vku.recruitment.ui.profile.password

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel
import vku.recruitment.R
import vku.recruitment.ui.components.Action
import vku.recruitment.ui.components.ErrorText
import vku.recruitment.ui.components.Field
import vku.recruitment.ui.components.Screen

@Composable
fun PasswordScreen(
    vm: PasswordViewModel = koinViewModel(),
    onBack: () -> Unit,
) {
    val loading by vm.loading.collectAsStateWithLifecycle()
    val error by vm.error.collectAsStateWithLifecycle()
    var old by remember { mutableStateOf("") }
    var new by remember { mutableStateOf("") }
    var confirmation by remember { mutableStateOf("") }

    Screen(stringResource(R.string.password_title), onBack) {
        Field(stringResource(R.string.password_old), old, { old = it }, password = true)
        Field(stringResource(R.string.password_new), new, { new = it }, password = true)
        Field(stringResource(R.string.password_confirm), confirmation, { confirmation = it }, password = true)
        ErrorText(error)
        Spacer(Modifier.height(dimensionResource(R.dimen.form_bottom_space)))
        Action(
            stringResource(R.string.password_update),
            { vm.updatePassword(old, new, confirmation, onBack) },
            enabled = !loading,
        )
    }
}
