package vku.recruitment.data.source.remote

import okhttp3.Interceptor
import okhttp3.Response
import vku.recruitment.data.local.Session
import vku.recruitment.utils.Constants.Network

/**
 * Adds `Accept: application/json` and the bearer token to every request. When the server
 * answers 401 for a signed-in user, the token is dropped and [onUnauthorized] fires so the
 * app can go back to the login screen.
 */
class AuthInterceptor(
    private val session: Session,
    private val onUnauthorized: () -> Unit,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val token = session.token
        val request = chain.request().newBuilder()
            .header(Network.HEADER_ACCEPT, Network.CONTENT_JSON)
            .apply { token?.let { header(Network.HEADER_AUTHORIZATION, Network.BEARER + it) } }
            .build()

        val response = chain.proceed(request)
        if (response.code == Network.HTTP_UNAUTHORIZED && token != null) {
            session.token = null
            onUnauthorized()
        }
        return response
    }
}
