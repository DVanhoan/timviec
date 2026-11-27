package vku.recruitment.data.source.remote

import com.google.gson.Gson
import vku.recruitment.data.models.AuthResponse
import vku.recruitment.data.models.ForgotPasswordRequest
import vku.recruitment.data.models.GoogleSignInRequest
import vku.recruitment.data.models.LoginRequest
import vku.recruitment.data.models.RegisterRequest
import vku.recruitment.data.models.ResetPasswordRequest

/** Sign-in, sign-up and password reset. */
interface AuthRemoteDataSource {
    suspend fun login(request: LoginRequest): AuthResponse
    suspend fun register(request: RegisterRequest): AuthResponse
    suspend fun google(request: GoogleSignInRequest): AuthResponse
    suspend fun logout()
    suspend fun forgotPassword(request: ForgotPasswordRequest)
    suspend fun resetPassword(request: ResetPasswordRequest)
}

class AuthRemoteDataSourceImpl(
    private val api: ApiService,
    private val gson: Gson,
) : AuthRemoteDataSource {

    override suspend fun login(request: LoginRequest) = safeApiCall(gson) { api.login(request) }

    override suspend fun register(request: RegisterRequest) = safeApiCall(gson) { api.register(request) }

    override suspend fun google(request: GoogleSignInRequest) = safeApiCall(gson) { api.googleSignIn(request) }

    override suspend fun logout() = safeApiCall(gson) { api.logout().requireSuccess() }

    override suspend fun forgotPassword(request: ForgotPasswordRequest) =
        safeApiCall(gson) { api.forgotPassword(request).requireSuccess() }

    override suspend fun resetPassword(request: ResetPasswordRequest) =
        safeApiCall(gson) { api.resetPassword(request).requireSuccess() }
}
