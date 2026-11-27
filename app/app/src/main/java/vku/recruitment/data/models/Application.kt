package vku.recruitment.data.models

import com.google.gson.annotations.SerializedName

/** A job application by the signed-in candidate. */
data class Application(
    @SerializedName("id") val id: Long = 0,
    @SerializedName("job_post_id") val jobId: Long = 0,
    @SerializedName("resume_id") val resumeId: Long = 0,
    @SerializedName("status") val status: String? = null,
    @SerializedName("cover_letter") val coverLetter: String? = null,
    @SerializedName("analysis_snapshot") val analysis: JobMatch? = null,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("updated_at") val updatedAt: String? = null,
    @SerializedName("interview_at") val interviewAt: String? = null,
    @SerializedName("interview_mode") val interviewMode: String? = null,
    @SerializedName("interview_location") val interviewLocation: String? = null,
    @SerializedName("interview_note") val interviewNote: String? = null,
    /** pending, accepted or declined. */
    @SerializedName("interview_response") val interviewResponse: String? = null,
    @SerializedName("job") val job: Job? = null,
    @SerializedName("resume") val resume: Resume? = null,
) {
    val isInterview: Boolean get() = status == STATUS_INTERVIEW

    companion object {
        const val STATUS_INTERVIEW = "interview"
        const val RESPONSE_PENDING = "pending"
        const val RESPONSE_ACCEPTED = "accepted"
        const val RESPONSE_DECLINED = "declined"
    }
}

/** Body of `POST /jobs/{id}/apply`. */
data class ApplyRequest(
    @SerializedName("cover_letter") val coverLetter: String,
    @SerializedName("interview_session_id") val interviewSessionId: Long?,
)

/** Body of `POST /applications/{id}/interview`. */
data class InterviewResponseRequest(@SerializedName("response") val response: String)
