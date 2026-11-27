package vku.recruitment

import java.time.LocalDate
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import vku.recruitment.extension.deadlineUiText
import vku.recruitment.utils.UiText

/** RS-10b: how the app words a job's deadline (the text itself lives in strings.xml). */
class DeadlineTextTest {
    private val today = LocalDate.of(2026, 11, 22)

    private fun res(value: UiText?) = value as UiText.Res

    @Test
    fun wordsTheDeadline() {
        assertEquals(R.string.deadline_today, res(deadlineUiText("2026-11-22T00:00:00.000000Z", today)).id)

        val soon = res(deadlineUiText("2026-11-25T00:00:00.000000Z", today))
        assertEquals(R.string.deadline_days_left, soon.id)
        assertArrayEquals(arrayOf<Any>("25/11/2026", 3L), soon.args)

        val later = res(deadlineUiText("2026-12-31", today))
        assertEquals(R.string.deadline_on, later.id)
        assertArrayEquals(arrayOf<Any>("31/12/2026"), later.args)

        assertNull(deadlineUiText("", today))
    }
}
