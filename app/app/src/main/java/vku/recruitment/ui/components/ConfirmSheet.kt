package vku.recruitment.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import vku.recruitment.R

/** Bottom sheet asking the user to confirm a destructive action. */
@Composable
fun ConfirmSheet(
    title: String,
    description: String,
    dismiss: () -> Unit,
    confirm: () -> Unit,
    button: String = stringResource(R.string.action_confirm),
) {
    Sheet(title, description, dismiss) {
        Action(stringResource(R.string.action_keep_editing), dismiss)
        Action(button, confirm, secondary = true)
    }
}

/** "Discard unsaved changes?" shown when leaving an edited form. */
@Composable
fun DiscardChangesSheet(dismiss: () -> Unit, discard: () -> Unit) {
    ConfirmSheet(
        title = stringResource(R.string.discard_title),
        description = stringResource(R.string.discard_description),
        dismiss = dismiss,
        confirm = discard,
        button = stringResource(R.string.discard_button),
    )
}
