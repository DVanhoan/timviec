package vku.recruitment.data.models

import com.google.gson.annotations.SerializedName

/** A job post as the API returns it (`/jobs`, `/jobs/{id}`, `/saved-jobs`). */
data class Job(
    @SerializedName("id") val id: Long = 0,
    @SerializedName("company_id") val companyId: Long = 0,
    @SerializedName("title") val title: String = "",
    @SerializedName("description") val description: String? = null,
    @SerializedName("requirements") val requirements: String? = null,
    @SerializedName("benefits") val benefits: String? = null,
    @SerializedName("skills") val skills: List<String>? = null,
    @SerializedName("location") val location: String? = null,
    @SerializedName("workplace") val workplace: String? = null,
    @SerializedName("category") val category: String? = null,
    @SerializedName("level") val level: String? = null,
    @SerializedName("employment_type") val employmentType: String? = null,
    @SerializedName("salary_min") val salaryMin: Long? = null,
    @SerializedName("salary_max") val salaryMax: Long? = null,
    @SerializedName("currency") val currency: String? = null,
    @SerializedName("experience_years") val experienceYears: Double? = null,
    @SerializedName("deadline") val deadline: String? = null,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("saved") val saved: Boolean = false,
    @SerializedName("application_id") val applicationId: Long? = null,
    @SerializedName("company") val company: Company? = null,
)

/** Reply of `POST/DELETE /jobs/{id}/save`. */
data class SaveState(@SerializedName("saved") val saved: Boolean = false)
