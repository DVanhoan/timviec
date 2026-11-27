package vku.recruitment.ui.profile.about

import androidx.activity.compose.BackHandler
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
import vku.recruitment.ui.components.DiscardChangesSheet
import vku.recruitment.ui.components.ErrorText
import vku.recruitment.ui.components.Field
import vku.recruitment.ui.components.Screen

private const val SUMMARY_LINES = 8

@Composable
fun AboutScreen(
    vm: AboutViewModel = koinViewModel(),
    onBack: () -> Unit,
) {
    val user by vm.user.collectAsStateWithLifecycle()
    val error by vm.error.collectAsStateWithLifecycle()
    val saved = user?.summary.orEmpty()

    var text by remember(saved) { mutableStateOf(saved) }
    var confirmDiscard by remember { mutableStateOf(false) }
    val leave = { if (text != saved) confirmDiscard = true else onBack() }
    BackHandler(onBack = leave)

    Screen(stringResource(R.string.about_title), leave) {
        if (user == null) {
            ErrorText(error)
            return@Screen
        }
        Field("", text, { text = it }, stringResource(R.string.about_hint), lines = SUMMARY_LINES)
        ErrorText(error)
        Spacer(Modifier.height(dimensionResource(R.dimen.form_bottom_space)))
        Action(stringResource(R.string.action_save), { vm.saveSummary(text, onBack) })
    }

    if (confirmDiscard) DiscardChangesSheet(dismiss = { confirmDiscard = false }, discard = onBack)
}
