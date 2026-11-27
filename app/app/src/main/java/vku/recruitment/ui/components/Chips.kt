@file:OptIn(ExperimentalLayoutApi::class)

package vku.recruitment.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.dimensionResource
import vku.recruitment.R

/** Wrapping row of tags. With [onSelect], tapping a tag selects it. */
@Composable
fun Chips(values: List<String>, selected: String = "", onSelect: ((String) -> Unit)? = null) {
    val gap = dimensionResource(R.dimen.chip_gap)
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(gap),
        verticalArrangement = Arrangement.spacedBy(gap),
    ) {
        values.forEach { value ->
            Tag(value, value == selected, onSelect?.let { select -> { select(value) } })
        }
    }
}
