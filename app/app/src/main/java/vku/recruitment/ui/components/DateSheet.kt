package vku.recruitment.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import java.time.LocalDate
import java.time.YearMonth
import vku.recruitment.R

private const val FIRST_YEAR = 1950
private const val MONTHS = 12

/** Bottom sheet to pick a date; [value] and the result are ISO `yyyy-MM-dd`. */
@Composable
fun DateSheet(title: String, value: String, dismiss: () -> Unit, choose: (String) -> Unit) {
    val parsed = remember(value) { runCatching { LocalDate.parse(value.take(10)) }.getOrDefault(LocalDate.now()) }
    var month by remember { mutableIntStateOf(parsed.monthValue) }
    var year by remember { mutableIntStateOf(parsed.year) }
    var day by remember { mutableIntStateOf(parsed.dayOfMonth) }
    val gap = dimensionResource(R.dimen.date_sheet_gap)

    Sheet(title, dismiss = dismiss) {
        Text(stringResource(R.string.date_month))
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(gap)) {
            (1..MONTHS).forEach { n -> Tag(n.toString(), n == month) { month = n } }
        }
        Text(stringResource(R.string.date_year))
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(gap)) {
            (LocalDate.now().year downTo FIRST_YEAR).forEach { n -> Tag(n.toString(), n == year) { year = n } }
        }
        Field(
            stringResource(R.string.date_day),
            day.toString(),
            { day = it.toIntOrNull() ?: 1 },
            keyboard = KeyboardType.Number,
        )
        Action(
            stringResource(R.string.action_save),
            {
                val lastDay = YearMonth.of(year, month).lengthOfMonth()
                choose(LocalDate.of(year, month, day.coerceIn(1, lastDay)).toString())
                dismiss()
            },
        )
        Action(stringResource(R.string.action_cancel), dismiss, secondary = true)
    }
}
