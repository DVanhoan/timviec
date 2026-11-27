package vku.recruitment.utils

import java.io.IOException
import vku.recruitment.R
import vku.recruitment.data.local.FileTooLargeException
import vku.recruitment.data.local.FileUnreadableException
import vku.recruitment.data.source.remote.ApiException

/** The message to show the user for a failure, in Vietnamese. */
fun Throwable.toUiText(): UiText = when (this) {
    is UserFacingException -> text
    is FileTooLargeException -> UiText.Res(R.string.error_file_too_large, limitMb)
    is FileUnreadableException -> UiText.Res(R.string.error_file_unreadable)
    is ApiException -> if (message.isNullOrBlank()) UiText.Res(R.string.error_server, status) else UiText.Raw(message.orEmpty())
    is IOException -> UiText.Res(R.string.error_network)
    else -> UiText.Res(R.string.error_unknown)
}
