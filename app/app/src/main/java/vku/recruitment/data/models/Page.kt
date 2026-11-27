package vku.recruitment.data.models

import com.google.gson.annotations.SerializedName

/** Laravel paginator: `{"data": [...], "current_page": 1, "last_page": 3, "total": 42}`. */
data class Page<T>(
    @SerializedName("data") val data: List<T> = emptyList(),
    @SerializedName("current_page") val currentPage: Int = 1,
    @SerializedName("last_page") val lastPage: Int = 1,
    @SerializedName("total") val total: Int = 0,
)
