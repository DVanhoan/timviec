package vku.recruitment.ui.community.company

import androidx.compose.foundation.BorderStroke
import android.content.Intent
import android.net.Uri
import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import org.koin.androidx.compose.koinViewModel
import vku.recruitment.R
import vku.recruitment.data.models.Company
import vku.recruitment.data.models.CompanyPhoto
import vku.recruitment.data.source.remote.ApiEndpoints
import vku.recruitment.ui.community.post.PostCardItem
import vku.recruitment.ui.components.Action
import vku.recruitment.ui.components.Avatar
import vku.recruitment.ui.components.ErrorText
import vku.recruitment.ui.components.JobCard
import vku.recruitment.ui.components.Paging
import vku.recruitment.ui.components.Screen
import vku.recruitment.ui.navigation.Routes
import vku.recruitment.ui.theme.AppDimens
import vku.recruitment.ui.theme.JobspotColors
import vku.recruitment.ui.theme.textSize

private const val LOGO_HALO_ALPHA = 0.3f

private enum class CompanyTab(@StringRes val title: Int) {
    About(R.string.company_tab_about),
    Posts(R.string.community_tab_posts),
    Jobs(R.string.company_tab_jobs),
}

@Composable
fun CompanyDetailScreen(
    id: Long,
    vm: CompanyDetailViewModel = koinViewModel(),
    onNavigate: (String) -> Unit,
    onBack: () -> Unit,
) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val error by vm.error.collectAsStateWithLifecycle()
    var tab by rememberSaveable { mutableStateOf(CompanyTab.About) }
    val context = LocalContext.current

    LaunchedEffect(id) { vm.loadCompany(id) }
    LaunchedEffect(id, tab) {
        when (tab) {
            CompanyTab.Posts -> vm.loadPosts(id, 1)
            CompanyTab.Jobs -> vm.loadJobs(id, 1)
            CompanyTab.About -> Unit
        }
    }

    Screen("", onBack) {
        ErrorText(error)
        val company = state.company ?: return@Screen
        CompanyHeader(company)
        CompanyActions(
            company = company,
            onFollow = vm::toggleFollow,
            onWebsite = { url -> context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) },
        )
        TabRow(selected = tab, onSelect = { tab = it })

        when (tab) {
            CompanyTab.About -> AboutTab(company, state.photos) {
                vm.startChat { chatId -> onNavigate(Routes.chat(chatId)) }
            }
            CompanyTab.Posts -> {
                if (state.posts.isEmpty()) EmptyNote(stringResource(R.string.company_no_posts))
                state.posts.forEach { post -> PostCardItem(post = post, onNavigate = onNavigate, onLike = {}) }
                Paging(state.postsPage, state.postsLastPage) { vm.loadPosts(id, it) }
            }
            CompanyTab.Jobs -> {
                if (state.jobs.isEmpty()) EmptyNote(stringResource(R.string.company_no_jobs))
                state.jobs.forEach { job -> JobCard(job, onNavigate) }
                Paging(state.jobsPage, state.jobsLastPage) { vm.loadJobs(id, it) }
            }
        }
    }
}

@Composable
private fun CompanyHeader(company: Company) {
    val name = company.name.orEmpty()
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AppDimens.SpaceSm),
    ) {
        Surface(shape = CircleShape, color = JobspotColors.Cyan.copy(alpha = LOGO_HALO_ALPHA), modifier = Modifier.size(AppDimens.AvatarXl)) {
            Box(contentAlignment = Alignment.Center) { Avatar(name = name, size = AppDimens.AvatarLg) }
        }
        Spacer(Modifier.height(AppDimens.SpaceXs))
        Text(text = name, style = MaterialTheme.typography.headlineSmall, color = JobspotColors.Ink, textAlign = TextAlign.Center)
        Text(
            text = company.location?.ifBlank { null } ?: stringResource(R.string.job_location_fallback),
            style = MaterialTheme.typography.bodyMedium,
            color = JobspotColors.Muted,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun CompanyActions(company: Company, onFollow: () -> Unit, onWebsite: (String) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppDimens.SpaceMd)) {
        Pill(
            text = stringResource(if (company.following) R.string.company_following else R.string.company_follow_plus),
            container = JobspotColors.Peach,
            content = JobspotColors.Ink,
            onClick = onFollow,
        )
        company.website?.takeIf { it.isNotBlank() }?.let { url ->
            Pill(
                text = stringResource(R.string.company_visit_website),
                container = JobspotColors.LavenderLight,
                content = JobspotColors.OnLavender,
                onClick = { onWebsite(url) },
            )
        }
    }
}

@Composable
private fun RowScope.Pill(text: String, container: Color, content: Color, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.weight(1f).height(AppDimens.IconButton),
        shape = RoundedCornerShape(dimensionResource(R.dimen.search_gap)),
        color = container,
    ) {
        Box(modifier = Modifier.fillMaxSize().clickable(onClick = onClick), contentAlignment = Alignment.Center) {
            Text(text = text, style = MaterialTheme.typography.titleSmall, color = content)
        }
    }
}

@Composable
private fun TabRow(selected: CompanyTab, onSelect: (CompanyTab) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppDimens.SpaceSm)) {
        CompanyTab.entries.forEach { tab ->
            val isSelected = selected == tab
            Surface(
                modifier = Modifier.weight(1f).height(AppDimens.IconButton).clickable { onSelect(tab) },
                shape = RoundedCornerShape(dimensionResource(R.dimen.search_gap)),
                color = if (isSelected) JobspotColors.Orange else MaterialTheme.colorScheme.surface,
                border = if (isSelected) null else BorderStroke(AppDimens.Border, JobspotColors.Border),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = stringResource(tab.title),
                        style = MaterialTheme.typography.titleSmall,
                        color = if (isSelected) JobspotColors.OnPrimary else JobspotColors.Ink,
                    )
                }
            }
        }
    }
}

@Composable
private fun AboutTab(company: Company, photos: List<CompanyPhoto>, onMessage: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.search_list_gap))) {
        Text(text = stringResource(R.string.job_about_company), style = MaterialTheme.typography.titleMedium, color = JobspotColors.Ink)
        Text(
            text = company.description?.ifBlank { null } ?: stringResource(R.string.job_company_missing),
            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = textSize(R.dimen.line_title_small)),
            color = JobspotColors.Muted,
        )
        CompanyFacts(company)
        if (photos.isNotEmpty()) PhotoStrip(photos)
        Spacer(Modifier.height(AppDimens.SpaceSm))
        Action(text = stringResource(R.string.company_message), onClick = onMessage)
    }
}

@Composable
private fun CompanyFacts(company: Company) {
    listOf(
        R.string.company_website to company.website,
        R.string.company_industry to company.industry,
        R.string.company_size to company.employeeSize,
        R.string.company_headquarters to company.location,
        R.string.company_type to company.companyType,
        R.string.company_founded to company.foundedYear?.toString(),
        R.string.company_specialization to company.specialization,
    ).forEach { (label, value) ->
        if (!value.isNullOrBlank()) {
            Column(verticalArrangement = Arrangement.spacedBy(AppDimens.SpaceXxs)) {
                Text(text = stringResource(label), style = MaterialTheme.typography.labelLarge, color = JobspotColors.Ink)
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (label == R.string.company_website) JobspotColors.Orange else JobspotColors.Muted,
                )
            }
        }
    }
}

@Composable
private fun PhotoStrip(photos: List<CompanyPhoto>) {
    Text(text = stringResource(R.string.company_photos), style = MaterialTheme.typography.titleMedium, color = JobspotColors.Ink)
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(AppDimens.SpaceMd),
    ) {
        photos.forEach { photo ->
            AsyncImage(
                model = ApiEndpoints.companyPhotoUrl(photo.id),
                contentDescription = null,
                modifier = Modifier
                    .width(dimensionResource(R.dimen.company_photo_width))
                    .height(dimensionResource(R.dimen.company_photo_height))
                    .clip(RoundedCornerShape(AppDimens.RadiusMd)),
                contentScale = ContentScale.Crop,
            )
        }
    }
}

@Composable
private fun EmptyNote(text: String) {
    Text(text = text, style = MaterialTheme.typography.bodyMedium, color = JobspotColors.Muted)
}
