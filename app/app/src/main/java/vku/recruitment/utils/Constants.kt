package vku.recruitment.utils

/** App-wide constants. Values that users see belong in res/values/strings.xml instead. */
object Constants {
    object Network {
        const val CONNECT_TIMEOUT_SECONDS = 15L
        const val READ_TIMEOUT_SECONDS = 60L
        const val CALL_TIMEOUT_SECONDS = 90L
        const val HEADER_ACCEPT = "Accept"
        const val HEADER_AUTHORIZATION = "Authorization"
        const val CONTENT_JSON = "application/json"
        const val BEARER = "Bearer "
        const val HTTP_UNAUTHORIZED = 401
    }

    object Upload {
        const val RESUME_MAX_BYTES = 5 * 1024 * 1024
        const val AVATAR_MAX_BYTES = 2 * 1024 * 1024
        const val POST_IMAGE_MAX_BYTES = 5 * 1024 * 1024

        /** File types the CV picker offers (server accepts pdf, docx, txt). */
        val RESUME_MIME_TYPES = arrayOf(
            "application/pdf",
            "text/plain",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
        )
    }

    object Prefs {
        const val FILE = "jobspot"
        const val KEY_TOKEN = "token"
        const val KEY_DARK = "dark"
        const val KEY_WELCOMED = "welcomed"
        const val KEYSTORE_ALIAS = "jobspot.session"
    }

    object Koin {
        const val TOKEN_EXPIRED_EVENT = "tokenExpiredEvent"
    }

    const val DEFAULT_CURRENCY = "VND"
    const val CURRENCY_USD = "USD"
}
