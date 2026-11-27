package vku.recruitment.data.repository

import vku.recruitment.data.models.Company
import vku.recruitment.data.models.CompanyPhoto
import vku.recruitment.data.models.Page
import vku.recruitment.data.source.remote.CompanyRemoteDataSource

/** Company pages and following. */
interface CompanyRepository {
    suspend fun getCompanies(page: Int = 1): Page<Company>
    suspend fun getCompany(id: Long): Company
    suspend fun setFollowing(id: Long, following: Boolean)
    suspend fun getPhotos(id: Long): List<CompanyPhoto>
}

class CompanyRepositoryImpl(
    private val dataSource: CompanyRemoteDataSource,
) : CompanyRepository {

    override suspend fun getCompanies(page: Int) = dataSource.getCompanies(page)

    override suspend fun getCompany(id: Long): Company = dataSource.getCompany(id)

    override suspend fun setFollowing(id: Long, following: Boolean) = dataSource.setFollowing(id, following)

    override suspend fun getPhotos(id: Long) = dataSource.getPhotos(id)
}
