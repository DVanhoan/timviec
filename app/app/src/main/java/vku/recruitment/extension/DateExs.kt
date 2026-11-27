package vku.recruitment.extension

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import vku.recruitment.R
import vku.recruitment.utils.UiText

private val dateFormat = DateTimeFormatter.ofPattern("dd/MM/yyyy")
private val dateTimeFormat = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")
private val vietnam = ZoneId.of("Asia/Ho_Chi_Minh")

private const val MINUTES_PER_HOUR = 60
private const val HOURS_PER_DAY = 24
private const val RELATIVE_DAYS = 30
private const val DEADLINE_SOON_DAYS = 7
private const val DATE_LENGTH = 10
private const val DATE_TIME_LENGTH = 16

/** "2024-12-17T18:44:09.000000Z" -> "5 phút trước", "3 ngày trước", "17/12/2024"... */
fun timeAgoText(iso: String, now: Instant = Instant.now()): UiText {
    val time = runCatching { OffsetDateTime.parse(iso).toInstant() }.getOrNull() ?: return UiText.Raw(iso.take(DATE_LENGTH))
    val elapsed = Duration.between(time, now)
    return when {
        elapsed.toMinutes() < 1 -> UiText.Res(R.string.time_just_now)
        elapsed.toMinutes() < MINUTES_PER_HOUR -> UiText.Res(R.string.time_minutes_ago, elapsed.toMinutes())
        elapsed.toHours() < HOURS_PER_DAY -> UiText.Res(R.string.time_hours_ago, elapsed.toHours())
        elapsed.toDays() < RELATIVE_DAYS -> UiText.Res(R.string.time_days_ago, elapsed.toDays())
        else -> UiText.Raw(dateFormat.format(time.atZone(ZoneId.systemDefault())))
    }
}

@Composable
@ReadOnlyComposable
fun timeAgo(iso: String): String = timeAgoText(iso).asString()

/** Same input, formatted as "dd/MM/yyyy HH:mm" in local time. */
fun dateTime(iso: String): String =
    runCatching { dateTimeFormat.format(OffsetDateTime.parse(iso).atZoneSameInstant(ZoneId.systemDefault())) }
        .getOrElse { iso.take(DATE_TIME_LENGTH) }

/**
 * "Hạn nộp 01/12/2026", "Hạn nộp 01/12/2026 · còn 3 ngày", "Hôm nay là hạn cuối";
 * null when the job has no deadline. Deadlines are calendar days in Vietnam.
 */
fun deadlineUiText(deadline: String, today: LocalDate = LocalDate.now(vietnam)): UiText? {
    val day = runCatching { LocalDate.parse(deadline.take(DATE_LENGTH)) }.getOrNull() ?: return null
    val left = ChronoUnit.DAYS.between(today, day)
    val date = dateFormat.format(day)
    return when {
        left == 0L -> UiText.Res(R.string.deadline_today)
        left in 1..DEADLINE_SOON_DAYS -> UiText.Res(R.string.deadline_days_left, date, left)
        else -> UiText.Res(R.string.deadline_on, date)
    }
}

@Composable
@ReadOnlyComposable
fun deadlineText(deadline: String): String? = deadlineUiText(deadline)?.asString()
