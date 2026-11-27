package vku.recruitment.data.source.remote

import android.net.Uri
import com.google.gson.Gson
import vku.recruitment.data.local.UploadFileReader
import vku.recruitment.data.models.Comment
import vku.recruitment.data.models.CommentRequest
import vku.recruitment.data.models.CreatePostRequest
import vku.recruitment.data.models.LikeRequest
import vku.recruitment.data.models.Page
import vku.recruitment.data.models.Post
import vku.recruitment.utils.Constants

/** Community posts and their comments. */
interface PostRemoteDataSource {
    suspend fun getPosts(query: Map<String, String>): Page<Post>
    suspend fun getPost(id: Long): Post
    suspend fun create(request: CreatePostRequest): Post
    suspend fun uploadImage(postId: Long, uri: Uri)
    suspend fun setLiked(postId: Long, liked: Boolean)
    suspend fun getComments(postId: Long): Page<Comment>
    suspend fun addComment(postId: Long, body: String)
}

class PostRemoteDataSourceImpl(
    private val api: ApiService,
    private val files: UploadFileReader,
    private val gson: Gson,
) : PostRemoteDataSource {

    override suspend fun getPosts(query: Map<String, String>) = safeApiCall(gson) { api.getPosts(query) }

    override suspend fun getPost(id: Long) = safeApiCall(gson) { api.getPost(id) }

    override suspend fun create(request: CreatePostRequest) = safeApiCall(gson) { api.createPost(request) }

    override suspend fun uploadImage(postId: Long, uri: Uri) {
        val part = files.read(uri, Constants.Upload.POST_IMAGE_MAX_BYTES)
        safeApiCall(gson) { api.uploadPostImage(postId, part).requireSuccess() }
    }

    override suspend fun setLiked(postId: Long, liked: Boolean) =
        safeApiCall(gson) { api.likePost(postId, LikeRequest(liked)).requireSuccess() }

    override suspend fun getComments(postId: Long) = safeApiCall(gson) { api.getComments(postId) }

    override suspend fun addComment(postId: Long, body: String) =
        safeApiCall(gson) { api.addComment(postId, CommentRequest(body)).requireSuccess() }
}
