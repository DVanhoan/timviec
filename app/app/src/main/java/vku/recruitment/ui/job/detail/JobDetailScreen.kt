@file:OptIn(ExperimentalMaterial3Api::class)

package vku.recruitment.ui.job.detail

import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Brush
import vku.recruitment.ui.components.bounceClick
import vku.recruitment.ui.components.softCard
import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel
import vku.recruitment.R
import vku.recruitment.data.models.Company
import vku.recruitment.data.models.Job
import vku.recruitment.extension.deadlineText
import vku.recruitment.extension.timeAgo
import vku.recruitment.ui.components.Action
import vku.recruitment.ui.components.Avatar
import vku.recruitment.ui.components.CategoryLabels
import vku.recruitment.ui.components.Chips
import vku.recruitment.ui.components.EmploymentLabels
import vku.recruitment.ui.components.ErrorText
import vku.recruitment.ui.components.LevelLabels
import vku.recruitment.ui.components.WorkplaceLabels
import vku.recruitment.ui.components.label
import vku.recruitment.ui.interview.InterviewDraft
import vku.recruitment.ui.navigation.Routes
import vku.recruitment.ui.theme.AppDimens
import vku.recruitment.ui.theme.JobspotColors
import vku.recruitment.ui.theme.Space
import vku.recruitment.ui.theme.textSize

private const val LOGO_HALO_ALPHA = 0.3f

private enum class JobTab(@StringRes val title: Int) {
    Description(R.string.job_tab_description),
    Company(R.string.job_tab_company),
}

@Composable
fun JobDetailScreen(
    id: Long,
    vm: JobDetailViewModel = koinViewModel(),
    onNavigate: (String) -> Unit,
    onBack: () -> Unit,
) {
    val job by vm.job.collectAsStateWithLifecycle()
    val error by vm.error.collectAsStateWithLifecycle()
    var tab by rememberSaveable { mutableStateOf(JobTab.Description) }

    LaunchedEffect(id) { vm.loadJob(id) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, stringResource(R.string.action_back))
                    }
                },
                actions = {
                    IconButton(onClick = {}) {
                        Icon(Icons.Outlined.MoreVert, stringResource(R.string.action_options))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
        bottomBar = {
            job?.let { current ->
                JobActions(
                    job = current,
                    onSave = vm::toggleSave,
                    onApply = {
                        val applicationId = current.applicationId
                        onNavigate(if (applicationId == null) Routes.apply(id) else Routes.application(applicationId))
                    },
                )
            }
        },
    ) { padding ->
        val current = job
        if (current == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                if (error == null) CircularProgressIndicator(color = JobspotColors.PrimaryDark) else ErrorText(error)
            }
            return@Scaffold
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Space.Page, vertical = AppDimens.SpaceSm),
            verticalArrangement = Arrangement.spacedBy(AppDimens.SpaceXl),
        ) {
            JobTitle(current)
            ErrorText(error)
            TabSwitch(selected = tab, onSelect = { tab = it })
            when (tab) {
                JobTab.Description -> DescriptionTab(
                    job = current,
                    onMatch = { onNavigate(Routes.match(id)) },
                    onPractice = {
                        InterviewDraft.jobTitle = current.title
                        onNavigate(Routes.interviewSetup(id))
                    },
                )
                JobTab.Company -> CompanyTab(
                    company = current.company ?: Company(),
                    onOpen = { onNavigate(Routes.company(current.company?.id ?: 0)) },
                )
            }
            Spacer(Modifier.height(AppDimens.SpaceXxxl))
        }
    }
}

@Composable
private fun JobTitle(job: Job) {
    val companyName = job.company?.name?.ifBlank { null } ?: stringResource(R.string.job_company_fallback)
    val location = job.location?.ifBlank { null } ?: stringResource(R.string.job_location_fallback)
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AppDimens.SpaceSm),
    ) {
        Surface(
            shape = CircleShape,
            color = JobspotColors.Cyan.copy(alpha = LOGO_HALO_ALPHA),
            modifier = Modifier.size(AppDimens.AvatarXl),
        ) {
            Box(contentAlignment = Alignment.Center) { Avatar(name = companyName, size = AppDimens.AvatarLg) }
        }
        Spacer(Modifier.height(AppDimens.SpaceXs))
        Text(
            text = job.title,
            style = MaterialTheme.typography.headlineSmall,
            color = JobspotColors.Ink,
            textAlign = TextAlign.Center,
        )
        Text(
            text = listOf(companyName, location, timeAgo(job.createdAt.orEmpty()))
                .filter { it.isNotBlank() }
                .joinToString(stringResource(R.string.separator_dot)),
            style = MaterialTheme.typography.bodyMedium,
            color = JobspotColors.Muted,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun TabSwitch(selected: JobTab, onSelect: (JobTab) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.job_card_gap)),
    ) {
        JobTab.entries.forEach { tab -> TabButton(tab, selected == tab) { onSelect(tab) } }
    }
}

@Composable
private fun RowScope.TabButton(tab: JobTab, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(AppDimens.RadiusMd)
    val fill = if (selected) {
        Modifier.background(Brush.horizontalGradient(listOf(JobspotColors.BrandStart, JobspotColors.BrandEnd)), shape)
    } else {
        Modifier.softCard(shape)
    }
    Box(
        modifier = Modifier
            .weight(1f)
            .height(AppDimens.IconButton)
            .bounceClick(onClick = onClick)
            .then(fill),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(tab.title),
            style = MaterialTheme.typography.titleMedium,
            color = if (selected) JobspotColors.OnPrimary else JobspotColors.Ink,
        )
    }
}

@Composable
private fun DescriptionTab(job: Job, onMatch: () -> Unit, onPractice: () -> Unit) {
    InfoBlock(stringResource(R.string.job_description)) {
        BodyText(job.description?.ifBlank { null } ?: stringResource(R.string.job_description_missing))
    }
    InfoBlock(stringResource(R.string.job_requirements)) {
        job.requirements?.takeIf { it.isNotBlank() }?.let { BodyText(it) }
        job.skills?.takeIf { it.isNotEmpty() }?.let { Chips(values = it) }
    }
    InfoBlock(stringResource(R.string.job_info)) {
        BodyText(jobInfo(job))
    }
    Action(text = stringResource(R.string.job_ai_match), onClick = onMatch, secondary = true)
    Action(text = stringResource(R.string.job_practice_interview), onClick = onPractice, secondary = true)
}

/** "Công nghệ · Chuyên viên / Từ xa · Toàn thời gian / Kinh nghiệm: 2 năm / Còn 5 ngày". */
@Composable
private fun jobInfo(job: Job): String {
    val years = job.experienceYears ?: 0.0
    val yearsText = if (years % 1.0 == 0.0) years.toInt().toString() else years.toString()
    return listOfNotNull(
        stringResource(R.string.job_info_pair, label(CategoryLabels, job.category), label(LevelLabels, job.level)),
        stringResource(
            R.string.job_info_pair,
            label(WorkplaceLabels, job.workplace),
            label(EmploymentLabels, job.employmentType),
        ),
        stringResource(R.string.job_experience_years, yearsText),
        job.deadline?.let { deadlineText(it) },
    ).joinToString("\n")
}

@Composable
private fun CompanyTab(company: Company, onOpen: () -> Unit) {
    InfoBlock(stringResource(R.string.job_about_company), spacing = AppDimens.SpaceMd) {
        BodyText(company.description?.ifBlank { null } ?: stringResource(R.string.job_company_missing))
        company.website?.takeIf { it.isNotBlank() }?.let {
            CompanyField(stringResource(R.string.company_website), it, JobspotColors.Orange)
        }
        company.industry?.takeIf { it.isNotBlank() }?.let {
            CompanyField(stringResource(R.string.company_industry), it, JobspotColors.Muted)
        }
        company.employeeSize?.takeIf { it.isNotBlank() }?.let {
            CompanyField(stringResource(R.string.company_size), it, JobspotColors.Muted)
        }
        Action(text = stringResource(R.string.job_open_company), onClick = onOpen, secondary = true)
    }
}

@Composable
private fun InfoBlock(
    title: String,
    spacing: androidx.compose.ui.unit.Dp = dimensionResource(R.dimen.search_gap),
    content: @Composable () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(spacing)) {
        Text(text = title, style = MaterialTheme.typography.titleMedium, color = JobspotColors.Ink)
        content()
    }
}

@Composable
private fun BodyText(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = textSize(R.dimen.line_title_small)),
        color = JobspotColors.Muted,
    )
}

@Composable
private fun CompanyField(title: String, value: String, valueColor: androidx.compose.ui.graphics.Color) {
    Text(text = title, style = MaterialTheme.typography.labelLarge, color = JobspotColors.Ink)
    Text(text = value, style = MaterialTheme.typography.bodyMedium, color = valueColor)
}

@Composable
private fun JobActions(job: Job, onSave: () -> Unit, onApply: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = AppDimens.ElevationLg,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = Space.Page, vertical = dimensionResource(R.dimen.bottom_action_padding)),
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.job_card_gap)),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                modifier = Modifier
                    .size(AppDimens.ButtonHeight)
                    .clickable(onClick = onSave),
                shape = RoundedCornerShape(AppDimens.RadiusMd),
                color = JobspotColors.LavenderLight,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (job.saved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = stringResource(R.string.job_save_short),
                        tint = if (job.saved) JobspotColors.Orange else JobspotColors.BrandText,
                        modifier = Modifier.size(AppDimens.IconMd),
                    )
                }
            }
            Action(
                text = stringResource(if (job.applicationId == null) R.string.job_apply_now else R.string.job_view_application),
                onClick = onApply,
                modifier = Modifier.weight(1f),
            )
        }
    }
}
