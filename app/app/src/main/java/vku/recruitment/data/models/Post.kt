package vku.recruitment.data.models

import com.google.gson.annotations.SerializedName

/** A community post. Counts and [likedCount] are computed by the server for the viewer. */
data class Post(
    @SerializedName("id") val id: Long = 0,
    @SerializedName("user_id") val userId: Long = 0,
    @SerializedName("job_post_id") val jobId: Long? = null,
    @SerializedName("title") val title: String = "",
    @SerializedName("body") val body: String? = null,
    @SerializedName("image") val image: String? = null,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("author_name") val authorName: String? = null,
    @SerializedName("author_location") val authorLocation: String? = null,
    @SerializedName("likes_count") val likesCount: Int = 0,
    @SerializedName("comments_count") val commentsCount: Int = 0,
    /** 1 when the viewer liked the post, else 0. */
    @SerializedName("liked") val likedCount: Int = 0,
) {
    val liked: Boolean get() = likedCount > 0
    val hasImage: Boolean get() = !image.isNullOrBlank()
}

data class Comment(
    @SerializedName("id") val id: Long = 0,
    @SerializedName("post_id") val postId: Long = 0,
    @SerializedName("user_id") val userId: Long = 0,
    @SerializedName("body") val body: String = "",
    @SerializedName("author_name") val authorName: String? = null,
    @SerializedName("created_at") val createdAt: String? = null,
)

data class CompanyPhoto(
    @SerializedName("id") val id: Long = 0,
    @SerializedName("company_id") val companyId: Long = 0,
)

/** Body of `POST /posts`. */
data class CreatePostRequest(
    @SerializedName("title") val title: String,
    @SerializedName("body") val body: String,
    @SerializedName("job_post_id") val jobId: Long?,
)

/** Body of `PUT /posts/{id}/like`. */
data class LikeRequest(@SerializedName("liked") val liked: Boolean)

/** Body of `PUT /companies/{id}/follow`. */
data class FollowRequest(@SerializedName("following") val following: Boolean)

/** Body of `POST /posts/{id}/comments`. */
data class CommentRequest(@SerializedName("body") val body: String)
