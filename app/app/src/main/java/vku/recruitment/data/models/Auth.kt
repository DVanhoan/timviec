package vku.recruitment.data.models

import com.google.gson.annotations.SerializedName

/** Reply of login, register and Google sign-in. */
data class AuthResponse(
    @SerializedName("token") val token: String = "",
    @SerializedName("user") val user: User = User(),
)

data class LoginRequest(
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String,
)

data class RegisterRequest(
    @SerializedName("name") val name: String,
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String,
    @SerializedName("role") val role: String = ROLE_CANDIDATE,
) {
    companion object {
        const val ROLE_CANDIDATE = "candidate"
    }
}

data class GoogleSignInRequest(@SerializedName("id_token") val idToken: String)

data class ForgotPasswordRequest(@SerializedName("email") val email: String)

data class ResetPasswordRequest(
    @SerializedName("email") val email: String,
    /** The code from the email. */
    @SerializedName("token") val code: String,
    @SerializedName("password") val password: String,
    @SerializedName("password_confirmation") val confirmation: String,
)
