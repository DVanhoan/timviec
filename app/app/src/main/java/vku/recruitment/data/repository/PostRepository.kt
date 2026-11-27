package vku.recruitment.data.repository

import android.net.Uri
import vku.recruitment.data.models.Comment
import vku.recruitment.data.models.CreatePostRequest
import vku.recruitment.data.models.Page
import vku.recruitment.data.models.Post
import vku.recruitment.data.source.remote.PostRemoteDataSource

/** Community posts. */
interface PostRepository {
    suspend fun getPosts(page: Int = 1): Page<Post>

    /** Posts written by the account of company [companyId]. */
    suspend fun getCompanyPosts(companyId: Long, page: Int = 1): Page<Post>
    suspend fun getPost(id: Long): Post

    /** Creates the post, attaches [image] if given, and returns the new post id. */
    suspend fun create(title: String, body: String, jobId: Long?, image: Uri?): Long
    suspend fun setLiked(postId: Long, liked: Boolean)
    suspend fun getComments(postId: Long): List<Comment>
    suspend fun addComment(postId: Long, body: String)
}

class PostRepositoryImpl(
    private val dataSource: PostRemoteDataSource,
) : PostRepository {

    override suspend fun getPosts(page: Int) = dataSource.getPosts(mapOf(QUERY_PAGE to page.toString()))

    override suspend fun getCompanyPosts(companyId: Long, page: Int) =
        dataSource.getPosts(mapOf(QUERY_COMPANY to companyId.toString(), QUERY_PAGE to page.toString()))

    override suspend fun getPost(id: Long) = dataSource.getPost(id)

    override suspend fun create(title: String, body: String, jobId: Long?, image: Uri?): Long {
        val post = dataSource.create(CreatePostRequest(title, body, jobId?.takeIf { it > 0 }))
        image?.let { dataSource.uploadImage(post.id, it) }
        return post.id
    }

    override suspend fun setLiked(postId: Long, liked: Boolean) = dataSource.setLiked(postId, liked)

    override suspend fun getComments(postId: Long): List<Comment> = dataSource.getComments(postId).data

    override suspend fun addComment(postId: Long, body: String) = dataSource.addComment(postId, body)

    private companion object {
        const val QUERY_PAGE = "page"
        const val QUERY_COMPANY = "company_id"
    }
}
