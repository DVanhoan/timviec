package vku.recruitment.data.source.remote

import com.google.gson.Gson
import vku.recruitment.data.models.Application
import vku.recruitment.data.models.ApplyRequest
import vku.recruitment.data.models.Dashboard
import vku.recruitment.data.models.Job
import vku.recruitment.data.models.JobMatch
import vku.recruitment.data.models.Page
import vku.recruitment.data.models.Recommendation

/** Job endpoints. Repositories depend on the interface, so tests can pass a fake. */
interface JobRemoteDataSource {
    suspend fun getDashboard(): Dashboard
    suspend fun searchJobs(query: Map<String, String>): Page<Job>
    suspend fun getJob(id: Long): Job
    suspend fun getMatch(id: Long): JobMatch
    suspend fun getRecommendations(): List<Recommendation>
    suspend fun apply(id: Long, request: ApplyRequest): Application
    suspend fun getSavedJobs(): List<Job>
    suspend fun clearSavedJobs()
    suspend fun setSaved(jobId: Long, saved: Boolean): Boolean
}

class JobRemoteDataSourceImpl(
    private val api: ApiService,
    private val gson: Gson,
) : JobRemoteDataSource {

    override suspend fun getDashboard() = safeApiCall(gson) { api.getDashboard() }

    override suspend fun searchJobs(query: Map<String, String>) = safeApiCall(gson) { api.searchJobs(query) }

    override suspend fun getJob(id: Long) = safeApiCall(gson) { api.getJob(id) }

    override suspend fun getMatch(id: Long) = safeApiCall(gson) { api.getJobMatch(id) }

    override suspend fun getRecommendations() = safeApiCall(gson) { api.getRecommendations() }

    override suspend fun apply(id: Long, request: ApplyRequest) = safeApiCall(gson) { api.applyJob(id, request) }

    override suspend fun getSavedJobs(): List<Job> = safeApiCall(gson) { api.getSavedJobs() }

    override suspend fun clearSavedJobs() = safeApiCall(gson) { api.clearSavedJobs().requireSuccess() }

    override suspend fun setSaved(jobId: Long, saved: Boolean): Boolean = safeApiCall(gson) {
        if (saved) api.saveJob(jobId).saved else api.unsaveJob(jobId).saved
    }
}
