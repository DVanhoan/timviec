package vku.recruitment.data.models

import com.google.gson.annotations.SerializedName

/** An uploaded CV and its AI analysis. */
data class Resume(
    @SerializedName("id") val id: Long = 0,
    @SerializedName("filename") val filename: String = "",
    /** pending, processing, ready or failed. */
    @SerializedName("status") val status: String? = null,
    @SerializedName("analysis") val analysis: ResumeAnalysis? = null,
    @SerializedName("error") val error: String? = null,
    @SerializedName("created_at") val createdAt: String? = null,
) {
    val isReady: Boolean get() = status == STATUS_READY

    companion object {
        const val STATUS_READY = "ready"
    }
}

data class ResumeAnalysis(
    @SerializedName("skills") val skills: List<String>? = null,
    @SerializedName("experience_years") val experienceYears: Double? = null,
)

/** Body of `PUT /resumes/{id}/analysis`: the candidate's corrections. */
data class ResumeAnalysisRequest(
    @SerializedName("skills") val skills: List<String>,
    @SerializedName("experience_years") val experienceYears: Double?,
)
