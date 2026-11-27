package vku.recruitment.data.source.remote

import android.net.Uri
import com.google.gson.Gson
import vku.recruitment.data.local.UploadFileReader
import vku.recruitment.data.models.Resume
import vku.recruitment.data.models.ResumeAnalysisRequest
import vku.recruitment.utils.Constants

interface ResumeRemoteDataSource {
    suspend fun getResumes(): List<Resume>
    suspend fun getResume(id: Long): Resume
    suspend fun upload(uri: Uri): Resume
    suspend fun select(id: Long): Resume
    suspend fun updateAnalysis(id: Long, request: ResumeAnalysisRequest): Resume
    suspend fun delete(id: Long)
    suspend fun download(id: Long): ByteArray
}

class ResumeRemoteDataSourceImpl(
    private val api: ApiService,
    private val files: UploadFileReader,
    private val gson: Gson,
) : ResumeRemoteDataSource {

    override suspend fun getResumes() = safeApiCall(gson) { api.getResumes() }

    override suspend fun getResume(id: Long) = safeApiCall(gson) { api.getResume(id) }

    override suspend fun upload(uri: Uri): Resume {
        val part = files.read(uri, Constants.Upload.RESUME_MAX_BYTES)
        return safeApiCall(gson) { api.uploadResume(part) }
    }

    override suspend fun select(id: Long) = safeApiCall(gson) { api.selectResume(id) }

    override suspend fun updateAnalysis(id: Long, request: ResumeAnalysisRequest) =
        safeApiCall(gson) { api.updateResumeAnalysis(id, request) }

    override suspend fun delete(id: Long) = safeApiCall(gson) { api.deleteResume(id).requireSuccess() }

    override suspend fun download(id: Long): ByteArray =
        safeApiCall(gson) { api.downloadResume(id).use { it.bytes() } }
}
