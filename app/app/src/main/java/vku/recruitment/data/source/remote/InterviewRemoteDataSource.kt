package vku.recruitment.data.source.remote

import com.google.gson.Gson
import vku.recruitment.data.models.AnswerRequest
import vku.recruitment.data.models.CreateInterviewRequest
import vku.recruitment.data.models.Interview

/** AI practice interviews. */
interface InterviewRemoteDataSource {
    suspend fun create(request: CreateInterviewRequest): Interview
    suspend fun list(): List<Interview>
    suspend fun get(id: Long): Interview
    suspend fun answer(id: Long, request: AnswerRequest): Interview
    suspend fun finish(id: Long): Interview
    suspend fun delete(id: Long)
}

class InterviewRemoteDataSourceImpl(
    private val api: ApiService,
    private val gson: Gson,
) : InterviewRemoteDataSource {

    override suspend fun create(request: CreateInterviewRequest) = safeApiCall(gson) { api.createInterview(request) }

    override suspend fun list() = safeApiCall(gson) { api.getInterviews() }

    override suspend fun get(id: Long) = safeApiCall(gson) { api.getInterview(id) }

    override suspend fun answer(id: Long, request: AnswerRequest) = safeApiCall(gson) { api.answerInterview(id, request) }

    override suspend fun finish(id: Long) = safeApiCall(gson) { api.finishInterview(id) }

    override suspend fun delete(id: Long) = safeApiCall(gson) { api.deleteInterview(id).requireSuccess() }
}
