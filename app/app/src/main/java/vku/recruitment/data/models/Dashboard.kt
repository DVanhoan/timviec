package vku.recruitment.data.models

import com.google.gson.annotations.SerializedName

/** Counters on the home screen (`GET /dashboard`). */
data class Dashboard(
    @SerializedName("remote") val remote: Int = 0,
    @SerializedName("full_time") val fullTime: Int = 0,
    @SerializedName("part_time") val partTime: Int = 0,
    @SerializedName("unread") val unread: Int = 0,
)
