package vku.recruitment.ui.interview

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import vku.recruitment.R
import vku.recruitment.ui.theme.AppDimens
import vku.recruitment.ui.theme.JobspotColors
import vku.recruitment.ui.theme.LocalInterviewRoomColors

private const val SUBTITLE_ALPHA = 0.8f

/** Card on the dark room background, used while preparing and while grading. */
@Composable
fun RoomStatusCard(
    title: String,
    subtitle: String,
    contentAlignment: Alignment.Horizontal = Alignment.Start,
    content: @Composable ColumnScope.() -> Unit,
) {
    val radius = AppDimens.RadiusXl
    Box(
        Modifier.fillMaxSize().background(LocalInterviewRoomColors.current.background),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            Modifier
                .padding(AppDimens.SpaceXxl)
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(radius)),
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(JobspotColors.Primary, RoundedCornerShape(topStart = radius, topEnd = radius))
                    .padding(AppDimens.SpaceXxl),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(title, color = JobspotColors.OnPrimary, style = MaterialTheme.typography.titleMedium)
                Text(
                    subtitle,
                    color = JobspotColors.OnPrimary.copy(alpha = SUBTITLE_ALPHA),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Column(
                Modifier.padding(AppDimens.SpaceXl),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.search_list_gap)),
                horizontalAlignment = contentAlignment,
                content = content,
            )
        }
    }
}
