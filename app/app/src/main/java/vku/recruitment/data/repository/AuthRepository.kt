package vku.recruitment.data.repository

import vku.recruitment.data.local.Session
import vku.recruitment.data.models.AuthResponse
import vku.recruitment.data.models.ForgotPasswordRequest
import vku.recruitment.data.models.GoogleSignInRequest
import vku.recruitment.data.models.LoginRequest
import vku.recruitment.data.models.RegisterRequest
import vku.recruitment.data.models.ResetPasswordRequest
import vku.recruitment.data.models.User
import vku.recruitment.data.source.remote.AuthRemoteDataSource

/** Sign-in state. Successful sign-ins store the token in [Session]. */
interface AuthRepository {
    /** [remember] keeps the token after the app is closed. */
    suspend fun login(email: String, password: String, remember: Boolean = true): User
    suspend fun register(name: String, email: String, password: String): User
    suspend fun loginWithGoogle(idToken: String): User

    /** Signs out on the server when possible; the local token is always cleared. */
    suspend fun logout()
    suspend fun forgotPassword(email: String)
    suspend fun resetPassword(email: String, code: String, password: String, confirmation: String)
}

class AuthRepositoryImpl(
    private val dataSource: AuthRemoteDataSource,
    private val session: Session,
) : AuthRepository {

    override suspend fun login(email: String, password: String, remember: Boolean): User {
        session.rememberLogin = remember
        return store(dataSource.login(LoginRequest(email.trim(), password)))
    }

    override suspend fun register(name: String, email: String, password: String): User =
        store(dataSource.register(RegisterRequest(name, email.trim(), password)))

    override suspend fun loginWithGoogle(idToken: String): User =
        store(dataSource.google(GoogleSignInRequest(idToken)))

    override suspend fun logout() {
        try {
            dataSource.logout()
        } finally {
            session.clear()
        }
    }

    override suspend fun forgotPassword(email: String) = dataSource.forgotPassword(ForgotPasswordRequest(email.trim()))

    override suspend fun resetPassword(email: String, code: String, password: String, confirmation: String) =
        dataSource.resetPassword(ResetPasswordRequest(email.trim(), code.trim(), password, confirmation))

    private fun store(response: AuthResponse): User {
        session.token = response.token
        return response.user
    }
}
