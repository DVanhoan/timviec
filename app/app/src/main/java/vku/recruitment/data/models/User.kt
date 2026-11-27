package vku.recruitment.data.models

import com.google.gson.annotations.SerializedName

/** The signed-in account (`GET /me`). */
data class User(
    @SerializedName("id") val id: Long = 0,
    @SerializedName("name") val name: String = "",
    @SerializedName("email") val email: String = "",
    @SerializedName("role") val role: String? = null,
    @SerializedName("summary") val summary: String? = null,
    @SerializedName("location") val location: String? = null,
    @SerializedName("phone") val phone: String? = null,
    @SerializedName("date_of_birth") val dateOfBirth: String? = null,
    @SerializedName("gender") val gender: String? = null,
    @SerializedName("avatar") val avatar: String? = null,
    @SerializedName("skills") val skills: List<String>? = null,
    @SerializedName("discoverable") val discoverable: Boolean = false,
    @SerializedName("selected_resume_id") val selectedResumeId: Long? = null,
    @SerializedName("preferences") val preferences: UserPreferences? = null,
    @SerializedName("updated_at") val updatedAt: String? = null,
) {
    val hasAvatar: Boolean get() = !avatar.isNullOrBlank()
}

/** App settings stored on the account. */
data class UserPreferences(
    @SerializedName("notifications") val notifications: Boolean = true,
    @SerializedName("dark_mode") val darkMode: Boolean = false,
)

/** Body of `PUT /me` for the "discoverable by employers" switch. */
data class DiscoverableRequest(@SerializedName("discoverable") val discoverable: Boolean)

/** Body of `PUT /password`. */
data class PasswordRequest(
    @SerializedName("current_password") val currentPassword: String,
    @SerializedName("password") val password: String,
    @SerializedName("password_confirmation") val confirmation: String,
)
