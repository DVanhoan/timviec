package vku.recruitment.data.models

import com.google.gson.annotations.SerializedName

/** A chat thread between a candidate and a company account. */
data class Conversation(
    @SerializedName("id") val id: Long = 0,
    @SerializedName("candidate_id") val candidateId: Long = 0,
    @SerializedName("employer_id") val employerId: Long = 0,
    /** The other person in the thread. */
    @SerializedName("peer") val peer: Peer? = null,
    @SerializedName("last_message") val lastMessage: Message? = null,
    @SerializedName("unread_count") val unreadCount: Int = 0,
    @SerializedName("updated_at") val updatedAt: String? = null,
)

data class Peer(
    @SerializedName("id") val id: Long = 0,
    @SerializedName("name") val name: String? = null,
    @SerializedName("role") val role: String? = null,
)

/** One chat message: text, a shared CV, or both. */
data class Message(
    @SerializedName("id") val id: Long = 0,
    @SerializedName("conversation_id") val conversationId: Long = 0,
    @SerializedName("user_id") val userId: Long = 0,
    @SerializedName("body") val body: String? = null,
    @SerializedName("resume_id") val resumeId: Long? = null,
    @SerializedName("resume_filename") val resumeFilename: String? = null,
    @SerializedName("read_at") val readAt: String? = null,
    @SerializedName("created_at") val createdAt: String? = null,
)

/** Body of `POST /conversations`. */
data class StartConversationRequest(@SerializedName("user_id") val userId: Long)

/** Body of `POST /conversations/{id}/messages`: text or a CV. */
data class SendMessageRequest(
    @SerializedName("body") val body: String? = null,
    @SerializedName("resume_id") val resumeId: Long? = null,
)
