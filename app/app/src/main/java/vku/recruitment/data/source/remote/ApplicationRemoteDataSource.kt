package vku.recruitment.data.source.remote

import com.google.gson.Gson
import vku.recruitment.data.models.Application
import vku.recruitment.data.models.InterviewResponseRequest

interface ApplicationRemoteDataSource {
    suspend fun getApplications(): List<Application>
    suspend fun getApplication(id: Long): Application
    suspend fun respondInterview(id: Long, response: String): Application
}

class ApplicationRemoteDataSourceImpl(
    private val api: ApiService,
    private val gson: Gson,
) : ApplicationRemoteDataSource {

    override suspend fun getApplications() = safeApiCall(gson) { api.getApplications() }

    override suspend fun getApplication(id: Long) = safeApiCall(gson) { api.getApplication(id) }

    override suspend fun respondInterview(id: Long, response: String) =
        safeApiCall(gson) { api.respondInterview(id, InterviewResponseRequest(response)) }
}
