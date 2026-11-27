package vku.recruitment.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import vku.recruitment.R
import vku.recruitment.ui.components.Action
import vku.recruitment.ui.components.Sheet

/** Sheet behind the "+" button: write a post or upload a CV. */
@Composable
fun CreateSheet(dismiss: () -> Unit, onNavigate: (String) -> Unit) {
    Sheet(
        title = stringResource(R.string.create_title),
        description = stringResource(R.string.create_description),
        dismiss = dismiss,
    ) {
        Action(
            text = stringResource(R.string.create_post),
            onClick = {
                dismiss()
                onNavigate(Routes.newPost())
            },
        )
        Action(
            text = stringResource(R.string.create_upload_cv),
            onClick = {
                dismiss()
                onNavigate(Routes.RESUMES)
            },
            secondary = true,
        )
    }
}
