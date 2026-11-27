package vku.recruitment.data.models

import com.google.gson.annotations.SerializedName

/** An in-app notification. [type] tells which screen [targetId] belongs to. */
data class AppNotification(
    @SerializedName("id") val id: Long = 0,
    @SerializedName("title") val title: String = "",
    @SerializedName("body") val body: String? = null,
    @SerializedName("type") val type: String? = null,
    @SerializedName("target_id") val targetId: Long? = null,
    @SerializedName("read_at") val readAt: String? = null,
    @SerializedName("created_at") val createdAt: String? = null,
) {
    val isUnread: Boolean get() = readAt == null

    companion object {
        const val TYPE_APPLICATION = "application"
        const val TYPE_CONVERSATION = "conversation"
        const val TYPE_INVITATION = "invitation"
        const val TYPE_JOB = "job"
    }
}
