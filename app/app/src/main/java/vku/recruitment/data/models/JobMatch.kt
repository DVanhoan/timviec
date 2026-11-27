package vku.recruitment.data.models

import com.google.gson.annotations.SerializedName

/** AI match between the selected CV and a job (`GET /jobs/{id}/match`). */
data class JobMatch(
    /** 0–100, or null when there is not enough data to score. */
    @SerializedName("score") val score: Double? = null,
    @SerializedName("explanation") val explanation: String? = null,
    @SerializedName("matched_skills") val matchedSkills: List<String>? = null,
    @SerializedName("missing_skills") val missingSkills: List<String>? = null,
    /** Score parts keyed by name (skills, experience, semantic…), each 0–1. */
    @SerializedName("components") val components: Map<String, MatchPart>? = null,
)

data class MatchPart(@SerializedName("value") val value: Double = 0.0)

/** One item of `GET /recommendations`. */
data class Recommendation(
    @SerializedName("job") val job: Job = Job(),
    @SerializedName("match") val match: JobMatch? = null,
    @SerializedName("preference") val preference: PreferenceFit? = null,
)

/** How well a job fits the candidate's stated preferences. */
data class PreferenceFit(
    @SerializedName("bonus") val bonus: Double = 0.0,
    @SerializedName("reasons") val reasons: List<String>? = null,
)
