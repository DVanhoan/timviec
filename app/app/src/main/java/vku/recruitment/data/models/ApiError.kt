package vku.recruitment.data.models

import com.google.gson.annotations.SerializedName

/** Laravel error body: `{"message": "...", "errors": {"field": ["..."]}}`. */
data class ApiError(
    @SerializedName("message") val message: String? = null,
    @SerializedName("errors") val errors: Map<String, List<String>>? = null,
) {
    /** The first field error if there is one, else the general message. */
    val firstMessage: String?
        get() = errors?.values?.firstOrNull()?.firstOrNull() ?: message
}
