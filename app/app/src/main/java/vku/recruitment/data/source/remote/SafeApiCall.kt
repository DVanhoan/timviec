package vku.recruitment.data.source.remote

import com.google.gson.Gson
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import retrofit2.Response
import vku.recruitment.data.models.ApiError
import vku.recruitment.data.source.remote.ApiException

/**
 * Runs a Retrofit call on [dispatcher] and turns an HTTP error into an [ApiException]
 * that carries the server's message, so every caller handles errors the same way.
 */
suspend fun <T> safeApiCall(
    gson: Gson,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    call: suspend () -> T,
): T = withContext(dispatcher) {
    try {
        call()
    } catch (e: HttpException) {
        throw e.toApiException(gson)
    }
}

/** For endpoints that answer 204 or whose body we do not need. Use inside [safeApiCall]. */
fun Response<*>.requireSuccess() {
    if (!isSuccessful) throw HttpException(this)
}

private fun HttpException.toApiException(gson: Gson): ApiException {
    val body = response()?.errorBody()?.string()
    val parsed = runCatching { gson.fromJson(body, ApiError::class.java) }.getOrNull()
    return ApiException(code(), parsed?.firstMessage.orEmpty())
}
