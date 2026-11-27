package vku.recruitment.data.repository

import vku.recruitment.data.local.Session
import vku.recruitment.data.models.JobPreferences
import vku.recruitment.data.models.PasswordRequest
import vku.recruitment.data.models.User
import vku.recruitment.data.models.UserPreferences
import vku.recruitment.data.source.remote.UserRemoteDataSource

/** The signed-in account, its app settings and job preferences. */
interface UserRepository {
    /** The signed-in user; also syncs the dark-mode setting into the session. */
    suspend fun getCurrentUser(): User

    /** Saves notification and dark-mode settings, and applies dark mode locally. */
    suspend fun updatePreferences(notifications: Boolean, darkMode: Boolean): UserPreferences

    /** "Cho phép nhà tuyển dụng tìm thấy tôi" (docs/ba/08-recruitment.md, RS-05, RB-09). */
    suspend fun updateDiscoverable(discoverable: Boolean): User

    suspend fun getJobPreferences(): JobPreferences
    suspend fun updateJobPreferences(preferences: JobPreferences): JobPreferences
    suspend fun updatePassword(oldPassword: String, newPassword: String, confirmation: String)
}

class UserRepositoryImpl(
    private val dataSource: UserRemoteDataSource,
    private val session: Session,
) : UserRepository {

    override suspend fun getCurrentUser(): User =
        dataSource.getMe().also { user ->
            user.preferences?.let { session.dark = it.darkMode }
        }

    override suspend fun updatePreferences(notifications: Boolean, darkMode: Boolean): UserPreferences =
        dataSource.updatePreferences(UserPreferences(notifications, darkMode)).also {
            session.dark = darkMode
        }

    override suspend fun updateDiscoverable(discoverable: Boolean): User = dataSource.updateDiscoverable(discoverable)

    override suspend fun getJobPreferences(): JobPreferences = dataSource.getJobPreferences()

    override suspend fun updateJobPreferences(preferences: JobPreferences): JobPreferences =
        dataSource.updateJobPreferences(preferences)

    override suspend fun updatePassword(oldPassword: String, newPassword: String, confirmation: String) =
        dataSource.updatePassword(PasswordRequest(oldPassword, newPassword, confirmation))
}
