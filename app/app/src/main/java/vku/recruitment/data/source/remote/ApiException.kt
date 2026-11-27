package vku.recruitment.data.source.remote

import java.io.IOException

/**
 * The server answered with an error. [message] is the server's own text (already Vietnamese),
 * so the UI can show it as is.
 */
class ApiException(val status: Int, message: String) : IOException(message)
