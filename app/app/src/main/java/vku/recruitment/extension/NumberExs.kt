package vku.recruitment.extension

/** "86.3" or "86" (no trailing ".0"), for scores and years. */
fun Double.compactText(): String = if (this % 1.0 == 0.0) toLong().toString() else toString()

/** 0.734 → 73 (percent, rounded down like the old screens). */
fun Double.toPercent(): Int = (this * 100).toInt()

private const val THOUSAND = 1_000.0
private const val MILLION = 1_000_000.0

/** 44 -> "44", 44_500 -> "44.5k", 1_200_000 -> "1.2M", like the Figma tiles. */
fun Int.compactCount(): String = when {
    this >= MILLION -> "${(this / MILLION).oneDecimal()}M"
    this >= THOUSAND -> "${(this / THOUSAND).oneDecimal()}k"
    else -> toString()
}

private fun Double.oneDecimal(): String = "%.1f".format(java.util.Locale.US, this).removeSuffix(".0")
