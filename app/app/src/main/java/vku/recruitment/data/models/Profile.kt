package vku.recruitment.data.models

import com.google.gson.annotations.SerializedName

/** `GET /profile`: the user and the entries of their profile. */
data class Profile(
    @SerializedName("user") val user: User = User(),
    @SerializedName("entries") val entries: List<ProfileEntry> = emptyList(),
    @SerializedName("stats") val stats: ProfileStats? = null,
) {
    fun entriesOf(kind: String): List<ProfileEntry> = entries.filter { it.kind == kind }
}

/** Counts shown in the profile header. */
data class ProfileStats(
    @SerializedName("following_companies") val followingCompanies: Int = 0,
    @SerializedName("applications") val applications: Int = 0,
)

/** One experience, education, language or award line of the profile. */
data class ProfileEntry(
    @SerializedName("id") val id: Long = 0,
    @SerializedName("kind") val kind: String = "",
    @SerializedName("data") val data: EntryData = EntryData(),
) {
    companion object {
        const val EXPERIENCE = "experience"
        const val EDUCATION = "education"
        const val LANGUAGE = "language"
        const val AWARD = "award"

        /** Display order on the profile screen. */
        val KINDS = listOf(EXPERIENCE, EDUCATION, LANGUAGE, AWARD)
    }
}

/**
 * Fields of an entry. Which ones are used depends on the kind; the server validates them.
 * Dates are ISO `yyyy-MM-dd`.
 */
data class EntryData(
    @SerializedName("title") val title: String? = null,
    @SerializedName("company") val company: String? = null,
    @SerializedName("level") val level: String? = null,
    @SerializedName("institution") val institution: String? = null,
    @SerializedName("field") val field: String? = null,
    @SerializedName("achievement") val achievement: String? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("first_language") val firstLanguage: Boolean? = null,
    @SerializedName("oral") val oral: Int? = null,
    @SerializedName("written") val written: Int? = null,
    @SerializedName("start_date") val startDate: String? = null,
    @SerializedName("end_date") val endDate: String? = null,
    @SerializedName("current") val current: Boolean? = null,
    @SerializedName("description") val description: String? = null,
)

/** Body of `POST /profile/entries` and `PUT /profile/entries/{id}`. */
data class EntryRequest(
    @SerializedName("kind") val kind: String,
    @SerializedName("data") val data: EntryData,
)

/** Body of `PUT /profile` from the edit screen. */
data class ProfileInfoRequest(
    @SerializedName("name") val name: String,
    @SerializedName("phone") val phone: String?,
    @SerializedName("location") val location: String?,
    @SerializedName("date_of_birth") val dateOfBirth: String?,
    @SerializedName("gender") val gender: String?,
)

/** Body of `PUT /profile` from the "about me" screen. */
data class ProfileSummaryRequest(
    @SerializedName("name") val name: String,
    @SerializedName("summary") val summary: String,
)

/** Body of `PUT /profile` from the skills screen. */
data class ProfileSkillsRequest(
    @SerializedName("name") val name: String,
    @SerializedName("skills") val skills: List<String>,
)

/** What the candidate is looking for (RS-07). */
data class JobPreferences(
    @SerializedName("roles") val roles: List<String> = emptyList(),
    @SerializedName("locations") val locations: List<String> = emptyList(),
    @SerializedName("employment_types") val employmentTypes: List<String> = emptyList(),
    @SerializedName("workplaces") val workplaces: List<String> = emptyList(),
    /** Minimum salary in millions VND per month. */
    @SerializedName("salary_min") val salaryMin: Int? = null,
    @SerializedName("alert") val alert: Boolean = false,
)
