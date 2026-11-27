package vku.recruitment.data.source.remote

import android.net.Uri
import com.google.gson.Gson
import vku.recruitment.data.local.UploadFileReader
import vku.recruitment.data.models.EntryRequest
import vku.recruitment.data.models.Profile
import vku.recruitment.data.models.ProfileEntry
import vku.recruitment.data.models.ProfileInfoRequest
import vku.recruitment.data.models.ProfileSkillsRequest
import vku.recruitment.data.models.ProfileSummaryRequest
import vku.recruitment.data.models.User
import vku.recruitment.utils.Constants

/** The candidate's profile: personal info, avatar, skills and entries. */
interface ProfileRemoteDataSource {
    suspend fun getProfile(): Profile
    suspend fun updateInfo(request: ProfileInfoRequest): User
    suspend fun updateSummary(request: ProfileSummaryRequest): User
    suspend fun updateSkills(request: ProfileSkillsRequest): User
    suspend fun uploadAvatar(uri: Uri): User
    suspend fun addEntry(request: EntryRequest): ProfileEntry
    suspend fun updateEntry(id: Long, request: EntryRequest): ProfileEntry
    suspend fun deleteEntry(id: Long)
}

class ProfileRemoteDataSourceImpl(
    private val api: ApiService,
    private val files: UploadFileReader,
    private val gson: Gson,
) : ProfileRemoteDataSource {

    override suspend fun getProfile() = safeApiCall(gson) { api.getProfile() }

    override suspend fun updateInfo(request: ProfileInfoRequest) = safeApiCall(gson) { api.updateProfile(request) }

    override suspend fun updateSummary(request: ProfileSummaryRequest) = safeApiCall(gson) { api.updateSummary(request) }

    override suspend fun updateSkills(request: ProfileSkillsRequest) = safeApiCall(gson) { api.updateSkills(request) }

    override suspend fun uploadAvatar(uri: Uri): User {
        val part = files.read(uri, Constants.Upload.AVATAR_MAX_BYTES)
        return safeApiCall(gson) { api.uploadAvatar(part) }
    }

    override suspend fun addEntry(request: EntryRequest) = safeApiCall(gson) { api.addEntry(request) }

    override suspend fun updateEntry(id: Long, request: EntryRequest) =
        safeApiCall(gson) { api.updateEntry(id, request) }

    override suspend fun deleteEntry(id: Long) = safeApiCall(gson) { api.deleteEntry(id).requireSuccess() }
}
