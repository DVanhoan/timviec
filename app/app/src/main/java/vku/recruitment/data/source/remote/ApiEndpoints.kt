package vku.recruitment.data.source.remote

object ApiEndpoints {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val AUTH_GOOGLE = "auth/google"
    const val LOGOUT = "logout"
    const val FORGOT_PASSWORD = "forgot-password"
    const val RESET_PASSWORD = "reset-password"

    const val ME = "me"
    const val PREFERENCES = "preferences"
    const val PASSWORD = "password"
    const val PROFILE = "profile"
    const val PROFILE_AVATAR = "profile/avatar"
    const val PROFILE_ENTRIES = "profile/entries"
    const val JOB_PREFERENCES = "job-preferences"

    const val RESUMES = "resumes"
    const val DASHBOARD = "dashboard"
    const val JOBS = "jobs"
    const val SAVED_JOBS = "saved-jobs"
    const val RECOMMENDATIONS = "recommendations"

    const val POSTS = "posts"
    const val COMPANIES = "companies"
    const val NOTIFICATIONS = "notifications"
    const val NOTIFICATIONS_READ_ALL = "notifications/read-all"
    const val APPLICATIONS = "applications"
    const val CONVERSATIONS = "conversations"
    const val INTERVIEWS = "interviews"

    /** Full URL of a post's picture; loaded with the app's authorised image loader. */
    fun postImageUrl(postId: Long): String = "${vku.recruitment.BuildConfig.API_BASE_URL}$POSTS/$postId/image"

    /** Full URL of a company photo. */
    fun companyPhotoUrl(photoId: Long): String = "${vku.recruitment.BuildConfig.API_BASE_URL}company-photos/$photoId"

    /** Full URL of a user's avatar; [version] busts the image cache after an upload. */
    fun userAvatarUrl(userId: Long, version: String?): String =
        "${vku.recruitment.BuildConfig.API_BASE_URL}users/$userId/avatar?v=${android.net.Uri.encode(version.orEmpty())}"
}
