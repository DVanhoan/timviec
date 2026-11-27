package vku.recruitment.data.repository

import vku.recruitment.data.models.Application
import vku.recruitment.data.models.ApplyRequest
import vku.recruitment.data.models.Dashboard
import vku.recruitment.data.models.Job
import vku.recruitment.data.models.JobMatch
import vku.recruitment.data.models.Page
import vku.recruitment.data.models.Recommendation
import vku.recruitment.data.source.remote.JobRemoteDataSource
import vku.recruitment.data.source.remote.ResumeRemoteDataSource
import vku.recruitment.utils.FilterKeys

interface JobRepository {
    suspend fun getDashboard(): Dashboard
    suspend fun getRecentJobs(limit: Int = 5): List<Job>

    /** Searches with the filter map (blank values are ignored). */
    suspend fun searchJobs(criteria: Map<String, String>, page: Int = 1): Page<Job>
    suspend fun getJob(id: Long): Job
    suspend fun getMatch(id: Long): JobMatch
    suspend fun getRecommendations(): List<Recommendation>

    /** Selects [resumeId] as the CV to send, then applies. */
    suspend fun apply(jobId: Long, resumeId: Long, coverLetter: String, interviewSessionId: Long? = null): Application

    suspend fun getSavedJobs(): List<Job>
    suspend fun clearSavedJobs()

    /** Saves or un-saves [jobId]; returns the new state from the server. */
    suspend fun setSaved(jobId: Long, saved: Boolean): Boolean
}

class JobRepositoryImpl(
    private val jobDataSource: JobRemoteDataSource,
    private val resumeDataSource: ResumeRemoteDataSource,
) : JobRepository {

    override suspend fun getDashboard(): Dashboard = jobDataSource.getDashboard()

    override suspend fun getRecentJobs(limit: Int): List<Job> =
        jobDataSource.searchJobs(mapOf(FilterKeys.PER_PAGE to limit.toString())).data

    override suspend fun searchJobs(criteria: Map<String, String>, page: Int): Page<Job> {
        val query = criteria.filterValues { it.isNotBlank() } + (FilterKeys.PAGE to page.toString())
        return jobDataSource.searchJobs(query)
    }

    override suspend fun getJob(id: Long): Job = jobDataSource.getJob(id)

    override suspend fun getMatch(id: Long): JobMatch = jobDataSource.getMatch(id)

    override suspend fun getRecommendations(): List<Recommendation> = jobDataSource.getRecommendations()

    override suspend fun apply(
        jobId: Long,
        resumeId: Long,
        coverLetter: String,
        interviewSessionId: Long?,
    ): Application {
        if (resumeId > 0) resumeDataSource.select(resumeId)
        return jobDataSource.apply(jobId, ApplyRequest(coverLetter, interviewSessionId))
    }

    override suspend fun getSavedJobs(): List<Job> = jobDataSource.getSavedJobs()

    override suspend fun clearSavedJobs() = jobDataSource.clearSavedJobs()

    override suspend fun setSaved(jobId: Long, saved: Boolean): Boolean = jobDataSource.setSaved(jobId, saved)
}
