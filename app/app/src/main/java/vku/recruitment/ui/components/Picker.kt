package vku.recruitment.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import vku.recruitment.R
import vku.recruitment.ui.theme.AppDimens
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

@Composable
fun Picker(
    title: String,
    values: List<String>,
    selected: String,
    dismiss: () -> Unit,
    choose: (String) -> Unit,
    searchable: Boolean = true,
    fullScreen: Boolean = false,
    label: (String) -> String = { it },
) {
    var query by remember { mutableStateOf("") }
    val options: @Composable ColumnScope.() -> Unit = {
        if (searchable) Field("", query, { query = it }, stringResource(R.string.picker_search))
        values
            .filter { label(it).contains(query, true) }
            .forEach { value ->
                Row(
                    Modifier.fillMaxWidth()
                        .clickable {
                            choose(value)
                            dismiss()
                        }
                        .padding(AppDimens.SpaceSm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(label(value), Modifier.weight(1f))
                    RadioButton(
                        selected == value,
                        {
                            choose(value)
                            dismiss()
                        },
                    )
                }
            }
        if (query.isNotBlank() && query !in values)
            Action(
                stringResource(R.string.picker_use_value, query),
                {
                    choose(query)
                    dismiss()
                },
                true,
            )
    }
    if (fullScreen) {
        Dialog(
            onDismissRequest = dismiss,
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            Screen(title, back = dismiss, content = options)
        }
    } else {
        Sheet(title, dismiss = dismiss, content = options)
    }
}
