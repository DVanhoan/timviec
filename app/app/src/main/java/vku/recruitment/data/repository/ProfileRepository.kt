package vku.recruitment.data.repository

import android.net.Uri
import vku.recruitment.data.models.EntryData
import vku.recruitment.data.models.EntryRequest
import vku.recruitment.data.models.Profile
import vku.recruitment.data.models.ProfileInfoRequest
import vku.recruitment.data.models.ProfileSkillsRequest
import vku.recruitment.data.models.ProfileSummaryRequest
import vku.recruitment.data.models.User
import vku.recruitment.data.source.remote.ProfileRemoteDataSource

/** The candidate's profile shown to employers. */
interface ProfileRepository {
    suspend fun getProfile(): Profile
    suspend fun updateInfo(request: ProfileInfoRequest): User
    suspend fun updateSummary(name: String, summary: String): User
    suspend fun updateSkills(name: String, skills: List<String>): User
    suspend fun uploadAvatar(uri: Uri): User

    /** Adds the entry when [id] is 0, otherwise updates it. */
    suspend fun saveEntry(id: Long, kind: String, data: EntryData)
    suspend fun deleteEntry(id: Long)
}

class ProfileRepositoryImpl(
    private val dataSource: ProfileRemoteDataSource,
) : ProfileRepository {

    override suspend fun getProfile(): Profile = dataSource.getProfile()

    override suspend fun updateInfo(request: ProfileInfoRequest): User = dataSource.updateInfo(request)

    override suspend fun updateSummary(name: String, summary: String): User =
        dataSource.updateSummary(ProfileSummaryRequest(name, summary))

    override suspend fun updateSkills(name: String, skills: List<String>): User =
        dataSource.updateSkills(ProfileSkillsRequest(name, skills))

    override suspend fun uploadAvatar(uri: Uri): User = dataSource.uploadAvatar(uri)

    override suspend fun saveEntry(id: Long, kind: String, data: EntryData) {
        val request = EntryRequest(kind, data)
        if (id == 0L) dataSource.addEntry(request) else dataSource.updateEntry(id, request)
    }

    override suspend fun deleteEntry(id: Long) = dataSource.deleteEntry(id)
}
