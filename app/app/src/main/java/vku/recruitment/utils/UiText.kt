package vku.recruitment.utils

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.res.stringResource

/**
 * Text for the UI that a ViewModel can build without a Context: either a string resource
 * or text that is already final (for example a message sent by the server).
 */
sealed interface UiText {
    data class Raw(val value: String) : UiText

    class Res(@StringRes val id: Int, vararg val args: Any) : UiText

    @Composable
    @ReadOnlyComposable
    fun asString(): String = when (this) {
        is Raw -> value
        is Res -> stringResource(id, *args)
    }

    fun asString(context: Context): String = when (this) {
        is Raw -> value
        is Res -> context.getString(id, *args)
    }
}
