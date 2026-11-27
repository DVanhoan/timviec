package vku.recruitment.data.models

import com.google.gson.annotations.SerializedName

/** A company page (`/companies/{id}`), or the short `company` object inside a job. */
data class Company(
    @SerializedName("id") val id: Long = 0,
    @SerializedName("user_id") val userId: Long = 0,
    @SerializedName("name") val name: String? = null,
    @SerializedName("description") val description: String? = null,
    @SerializedName("website") val website: String? = null,
    @SerializedName("location") val location: String? = null,
    @SerializedName("industry") val industry: String? = null,
    @SerializedName("employee_size") val employeeSize: String? = null,
    @SerializedName("company_type") val companyType: String? = null,
    @SerializedName("founded_year") val foundedYear: Int? = null,
    @SerializedName("specialization") val specialization: String? = null,
    @SerializedName("logo_url") val logoUrl: String? = null,
    @SerializedName("followers_count") val followersCount: Int = 0,
    @SerializedName("following") val following: Boolean = false,
)
