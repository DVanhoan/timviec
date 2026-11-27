package vku.recruitment.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import vku.recruitment.R
import vku.recruitment.ui.theme.AppDimens

/** "‹ 2 / 5 ›" pager; hidden when there is only one page. */
@Composable
fun Paging(page: Int, total: Int, onChange: (Int) -> Unit) {
    if (total <= 1) return
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (page > 1) {
            IconButton(onClick = { onChange(page - 1) }) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, stringResource(R.string.paging_previous))
            }
        }
        Text(stringResource(R.string.paging_position, page, total), Modifier.padding(horizontal = AppDimens.SpaceLg))
        if (page < total) {
            IconButton(onClick = { onChange(page + 1) }) {
                Icon(Icons.AutoMirrored.Outlined.ArrowForward, stringResource(R.string.paging_next))
            }
        }
    }
}
