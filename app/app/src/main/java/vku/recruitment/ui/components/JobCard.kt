package vku.recruitment.ui.components

import vku.recruitment.ui.navigation.Routes

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import vku.recruitment.R
import vku.recruitment.data.models.Job
import vku.recruitment.extension.deadlineText
import vku.recruitment.extension.isUsd
import vku.recruitment.extension.salaryRange
import vku.recruitment.extension.timeAgo
import vku.recruitment.ui.theme.AppDimens
import vku.recruitment.ui.theme.JobspotColors

@Composable
fun JobCard(
    job: Job,
    go: (String) -> Unit,
    save: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val cardGap = dimensionResource(R.dimen.job_card_gap)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .bounceClick { go(Routes.job(job.id)) }
            .softCard(RoundedCornerShape(AppDimens.RadiusCard)),
    ) {
        Column(
            modifier = Modifier.padding(AppDimens.SpaceXl),
            verticalArrangement = Arrangement.spacedBy(cardGap),
        ) {
            JobCardHeader(job, save, cardGap)

            val tags = listOf(
                label(CategoryLabels, job.category.orEmpty()),
                label(EmploymentLabels, job.employmentType.orEmpty()),
                label(LevelLabels, job.level.orEmpty()),
            ).filter { it.isNotBlank() }
            if (tags.isNotEmpty()) Chips(values = tags)

            JobCardFooter(job)
        }
    }
}

@Composable
private fun JobCardHeader(job: Job, save: (() -> Unit)?, gap: Dp) {
    val companyName = job.company?.name?.ifBlank { null } ?: stringResource(R.string.job_company_fallback)
    val location = job.location?.ifBlank { null } ?: stringResource(R.string.job_location_fallback)

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(gap),
    ) {
        Avatar(name = companyName, size = AppDimens.AvatarMd)
        Column(Modifier.weight(1f)) {
            Text(
                text = job.title,
                style = MaterialTheme.typography.titleMedium,
                color = JobspotColors.Ink,
            )
            Spacer(Modifier.height(dimensionResource(R.dimen.job_card_title_gap)))
            Text(
                text = stringResource(R.string.job_company_location, companyName, location),
                style = MaterialTheme.typography.bodyMedium,
                color = JobspotColors.Muted,
            )
        }
        if (save != null) {
            IconButton(onClick = save) {
                Icon(
                    imageVector = if (job.saved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = stringResource(R.string.job_save),
                    tint = if (job.saved) JobspotColors.Orange else JobspotColors.Subtle,
                    modifier = Modifier.size(AppDimens.IconMd),
                )
            }
        }
    }
}

@Composable
private fun JobCardFooter(job: Job) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val postedText = job.deadline?.let { deadlineText(it) }
            ?: job.createdAt?.takeIf { it.isNotBlank() }?.let { timeAgo(it) }
            ?: stringResource(R.string.job_just_posted)
        Text(
            text = postedText,
            style = MaterialTheme.typography.bodySmall,
            color = JobspotColors.Subtle,
        )

        val range = job.salaryRange()
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = when {
                    range == null -> stringResource(R.string.job_salary_negotiable)
                    job.isUsd -> stringResource(R.string.job_salary_usd, range)
                    else -> stringResource(R.string.job_salary_million, range)
                },
                style = MaterialTheme.typography.titleMedium,
                color = JobspotColors.Ink,
            )
            if (range != null) {
                Text(
                    text = stringResource(R.string.job_salary_per_month),
                    style = MaterialTheme.typography.bodySmall,
                    color = JobspotColors.Subtle,
                    modifier = Modifier.padding(
                        start = AppDimens.SpaceXxs,
                        bottom = dimensionResource(R.dimen.job_card_suffix_bottom),
                    ),
                )
            }
        }
    }
}
