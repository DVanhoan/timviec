package vku.recruitment.extension

import vku.recruitment.data.models.Job
import vku.recruitment.utils.Constants

private const val MILLION = 1_000_000
private const val THOUSAND = 1_000

val Job.isUsd: Boolean
    get() = currency == Constants.CURRENCY_USD

/**
 * Salary range as numbers only: "10 - 18" (millions VND) or "20k - 50k" (USD).
 * Null when the job has no salary ("Thỏa thuận"); the unit is added by the UI from strings.xml.
 */
fun Job.salaryRange(): String? {
    val min = salaryMin ?: 0
    val max = salaryMax ?: 0
    if (min <= 0 && max <= 0) return null

    fun format(value: Long) = if (isUsd) "${value / THOUSAND}k" else "${value / MILLION}"

    return if (min > 0 && max > 0 && min != max) {
        "${format(min)} - ${format(max)}"
    } else {
        format(maxOf(min, max))
    }
}
