package vku.recruitment.data.source.remote

import com.google.gson.Gson
import vku.recruitment.data.models.Company
import vku.recruitment.data.models.CompanyPhoto
import vku.recruitment.data.models.FollowRequest
import vku.recruitment.data.models.Page

interface CompanyRemoteDataSource {
    suspend fun getCompanies(page: Int): Page<Company>
    suspend fun getCompany(id: Long): Company
    suspend fun setFollowing(id: Long, following: Boolean)
    suspend fun getPhotos(id: Long): List<CompanyPhoto>
}

class CompanyRemoteDataSourceImpl(
    private val api: ApiService,
    private val gson: Gson,
) : CompanyRemoteDataSource {

    override suspend fun getCompanies(page: Int) = safeApiCall(gson) { api.getCompanies(page) }

    override suspend fun getCompany(id: Long): Company = safeApiCall(gson) { api.getCompany(id) }

    override suspend fun setFollowing(id: Long, following: Boolean) =
        safeApiCall(gson) { api.followCompany(id, FollowRequest(following)).requireSuccess() }

    override suspend fun getPhotos(id: Long) = safeApiCall(gson) { api.getCompanyPhotos(id) }
}
