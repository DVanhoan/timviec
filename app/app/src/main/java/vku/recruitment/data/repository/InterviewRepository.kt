package vku.recruitment.data.repository

import vku.recruitment.data.models.AnswerRequest
import vku.recruitment.data.models.CreateInterviewRequest
import vku.recruitment.data.models.Interview
import vku.recruitment.data.source.remote.InterviewRemoteDataSource

/** AI practice interviews: create, answer turn by turn, grade, history. */
interface InterviewRepository {
    suspend fun create(role: String, level: String, language: String, mode: String, count: Int, jobId: Long? = null): Interview
    suspend fun list(): List<Interview>
    suspend fun get(id: Long): Interview

    /** Sends the answer; the reply carries the next turn (follow-up or next question). */
    suspend fun answer(id: Long, position: Int, text: String): Interview

    /** Ends the session and grades the answered questions. */
    suspend fun finish(id: Long): Interview
    suspend fun delete(id: Long)
}

class InterviewRepositoryImpl(
    private val dataSource: InterviewRemoteDataSource,
) : InterviewRepository {

    override suspend fun create(role: String, level: String, language: String, mode: String, count: Int, jobId: Long?) =
        dataSource.create(
            CreateInterviewRequest(
                role = role.takeIf { jobId == null },
                jobId = jobId,
                level = level,
                language = language,
                mode = mode,
                questionCount = count,
            ),
        )

    override suspend fun list() = dataSource.list()

    override suspend fun get(id: Long) = dataSource.get(id)

    override suspend fun answer(id: Long, position: Int, text: String) = dataSource.answer(id, AnswerRequest(position, text))

    override suspend fun finish(id: Long) = dataSource.finish(id)

    override suspend fun delete(id: Long) = dataSource.delete(id)
}
