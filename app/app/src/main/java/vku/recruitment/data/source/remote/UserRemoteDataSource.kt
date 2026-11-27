package vku.recruitment.data.source.remote

import com.google.gson.Gson
import vku.recruitment.data.models.DiscoverableRequest
import vku.recruitment.data.models.JobPreferences
import vku.recruitment.data.models.PasswordRequest
import vku.recruitment.data.models.User
import vku.recruitment.data.models.UserPreferences

/** The signed-in account and its settings. */
interface UserRemoteDataSource {
    suspend fun getMe(): User
    suspend fun updatePreferences(preferences: UserPreferences): UserPreferences
    suspend fun updateDiscoverable(discoverable: Boolean): User
    suspend fun updatePassword(request: PasswordRequest)
    suspend fun getJobPreferences(): JobPreferences
    suspend fun updateJobPreferences(preferences: JobPreferences): JobPreferences
}

class UserRemoteDataSourceImpl(
    private val api: ApiService,
    private val gson: Gson,
) : UserRemoteDataSource {

    override suspend fun getMe() = safeApiCall(gson) { api.getMe() }

    override suspend fun updatePreferences(preferences: UserPreferences) =
        safeApiCall(gson) { api.updatePreferences(preferences) }

    override suspend fun updateDiscoverable(discoverable: Boolean) =
        safeApiCall(gson) { api.updateDiscoverable(DiscoverableRequest(discoverable)) }

    override suspend fun updatePassword(request: PasswordRequest) =
        safeApiCall(gson) { api.updatePassword(request).requireSuccess() }

    override suspend fun getJobPreferences() = safeApiCall(gson) { api.getJobPreferences() }

    override suspend fun updateJobPreferences(preferences: JobPreferences) =
        safeApiCall(gson) { api.updateJobPreferences(preferences) }
}
