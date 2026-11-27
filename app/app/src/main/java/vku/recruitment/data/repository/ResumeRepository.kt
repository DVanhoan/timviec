package vku.recruitment.data.repository

import android.net.Uri
import vku.recruitment.data.local.CachedFile
import vku.recruitment.data.local.FileCache
import vku.recruitment.data.models.Resume
import vku.recruitment.data.models.ResumeAnalysisRequest
import vku.recruitment.data.source.remote.ResumeRemoteDataSource

/** Uploaded CVs and their AI analysis. */
interface ResumeRepository {
    suspend fun getResumes(): List<Resume>
    suspend fun getResume(id: Long): Resume
    suspend fun upload(uri: Uri): Resume
    suspend fun select(id: Long): Resume
    suspend fun updateAnalysis(id: Long, skills: List<String>, experienceYears: Double?): Resume
    suspend fun delete(id: Long)
    suspend fun download(id: Long): ByteArray

    /** Downloads the CV file into the cache so another app can open it. */
    suspend fun downloadToCache(id: Long, filename: String): CachedFile
}

class ResumeRepositoryImpl(
    private val dataSource: ResumeRemoteDataSource,
    private val fileCache: FileCache,
) : ResumeRepository {

    override suspend fun getResumes() = dataSource.getResumes()

    override suspend fun getResume(id: Long) = dataSource.getResume(id)

    override suspend fun upload(uri: Uri) = dataSource.upload(uri)

    override suspend fun select(id: Long) = dataSource.select(id)

    override suspend fun updateAnalysis(id: Long, skills: List<String>, experienceYears: Double?) =
        dataSource.updateAnalysis(id, ResumeAnalysisRequest(skills, experienceYears))

    override suspend fun delete(id: Long) = dataSource.delete(id)

    override suspend fun download(id: Long) = dataSource.download(id)

    override suspend fun downloadToCache(id: Long, filename: String): CachedFile =
        fileCache.save(CACHE_FOLDER, "$id-$filename", dataSource.download(id))

    private companion object {
        const val CACHE_FOLDER = "resumes"
    }
}
