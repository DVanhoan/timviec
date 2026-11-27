package vku.recruitment.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import vku.recruitment.R
import vku.recruitment.data.models.Job
import vku.recruitment.ui.theme.AppDimens

/** Company logo, job title and "company · location", centred. */
@Composable
fun JobHeader(job: Job) {
    Column(
        Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.search_gap)),
    ) {
        val companyName = job.company?.name.orEmpty()
        Avatar(companyName, AppDimens.AvatarXl)
        Text(text = job.title, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        val location = job.location.orEmpty()
        Text(
            text = if (location.isBlank()) companyName else stringResource(R.string.job_header_meta, companyName, location),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}
