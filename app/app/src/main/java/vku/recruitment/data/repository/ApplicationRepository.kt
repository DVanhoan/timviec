package vku.recruitment.data.repository

import vku.recruitment.data.models.Application
import vku.recruitment.data.source.remote.ApplicationRemoteDataSource

/** The candidate's own applications and interview invitations. */
interface ApplicationRepository {
    suspend fun getApplications(): List<Application>
    suspend fun getApplication(id: Long): Application

    /** Accepts or declines an interview invitation ([Application.RESPONSE_ACCEPTED] / DECLINED). */
    suspend fun respondInterview(id: Long, response: String): Application
}

class ApplicationRepositoryImpl(
    private val dataSource: ApplicationRemoteDataSource,
) : ApplicationRepository {

    override suspend fun getApplications() = dataSource.getApplications()

    override suspend fun getApplication(id: Long) = dataSource.getApplication(id)

    override suspend fun respondInterview(id: Long, response: String) = dataSource.respondInterview(id, response)
}
