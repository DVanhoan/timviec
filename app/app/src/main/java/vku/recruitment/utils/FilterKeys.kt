package vku.recruitment.utils

/** Query keys of `GET /jobs`, shared by Home, Search and Filter through the filter map. */
object FilterKeys {
    const val QUERY = "q"
    const val LOCATION = "location"
    const val CATEGORY = "category"
    const val LEVEL = "level"
    const val EMPLOYMENT_TYPE = "employment_type"
    const val WORKPLACE = "workplace"
    const val SALARY_MIN = "salary_min"
    const val SALARY_MAX = "salary_max"
    const val POSTED_DAYS = "posted_days"
    const val COMPANY_ID = "company_id"
    const val PER_PAGE = "per_page"
    const val PAGE = "page"

    const val WORKPLACE_REMOTE = "remote"
    const val FULL_TIME = "full_time"
    const val PART_TIME = "part_time"
}
