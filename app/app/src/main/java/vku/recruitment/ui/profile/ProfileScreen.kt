package vku.recruitment.ui.profile

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.outlined.Work
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel
import vku.recruitment.R
import vku.recruitment.data.models.Profile
import vku.recruitment.data.models.ProfileEntry
import vku.recruitment.ui.components.ErrorText
import vku.recruitment.ui.components.Screen
import vku.recruitment.ui.components.Section
import vku.recruitment.ui.components.SettingRow
import vku.recruitment.ui.navigation.Routes

/** Title of each entry kind, e.g. "Kinh nghiệm làm việc". */
@StringRes
fun entryTitle(kind: String): Int = when (kind) {
    ProfileEntry.EXPERIENCE -> R.string.entry_experience
    ProfileEntry.EDUCATION -> R.string.entry_education
    ProfileEntry.LANGUAGE -> R.string.entry_language
    else -> R.string.entry_award
}

private fun entryIcon(kind: String): ImageVector = when (kind) {
    ProfileEntry.EXPERIENCE -> Icons.Outlined.Work
    ProfileEntry.EDUCATION -> Icons.Outlined.School
    ProfileEntry.LANGUAGE -> Icons.Outlined.Translate
    else -> Icons.Outlined.EmojiEvents
}

@Composable
fun ProfileScreen(
    vm: ProfileViewModel = koinViewModel(),
    onNavigate: (String) -> Unit,
    onBack: (() -> Unit)? = null,
    bottomBar: @Composable () -> Unit = {},
) {
    val profile by vm.profile.collectAsStateWithLifecycle()
    val error by vm.error.collectAsStateWithLifecycle()

    // Reload when coming back from an editor.
    LaunchedEffect(Unit) { vm.loadProfile() }

    Screen(stringResource(R.string.profile_title), onBack, bottom = bottomBar) {
        ErrorText(error)
        profile?.let { ProfileContent(it, onNavigate) }
    }
}

@Composable
private fun ProfileContent(profile: Profile, onNavigate: (String) -> Unit) {
    val user = profile.user
    ProfileHero(user, profile.stats, onNavigate)

    SettingRow(
        title = stringResource(R.string.about_title),
        value = user.summary.orEmpty(),
        icon = Icons.Outlined.Add,
        leadingIcon = Icons.Outlined.Person,
    ) { onNavigate(Routes.ABOUT) }

    ProfileEntry.KINDS.forEach { kind -> EntrySection(kind, profile.entriesOf(kind), onNavigate) }

    SettingRow(
        title = stringResource(R.string.skills_title),
        value = user.skills.orEmpty().joinToString(stringResource(R.string.separator_middle_dot)),
        icon = Icons.Outlined.Add,
        leadingIcon = Icons.Outlined.WorkspacePremium,
    ) { onNavigate(Routes.SKILLS) }

    SettingRow(
        title = stringResource(R.string.profile_cv),
        value = stringResource(R.string.profile_cv_hint),
        icon = Icons.Outlined.ChevronRight,
        leadingIcon = Icons.Outlined.Description,
    ) { onNavigate(Routes.RESUMES) }

    SettingRow(
        title = stringResource(R.string.applications_title),
        value = stringResource(R.string.profile_applications_hint),
        icon = Icons.Outlined.ChevronRight,
        leadingIcon = Icons.Outlined.WorkOutline,
    ) { onNavigate(Routes.APPLICATIONS) }
}

@Composable
private fun EntrySection(kind: String, entries: List<ProfileEntry>, onNavigate: (String) -> Unit) {
    val title = stringResource(entryTitle(kind))
    val icon = entryIcon(kind)
    if (entries.isEmpty()) {
        SettingRow(title = title, icon = Icons.Outlined.Add, leadingIcon = icon) { onNavigate(Routes.entry(kind)) }
        return
    }
    Section(title, stringResource(R.string.action_add)) { onNavigate(Routes.entry(kind)) }
    entries.forEach { entry ->
        SettingRow(
            title = entryHeadline(entry) ?: title,
            value = entrySubtitle(entry),
            icon = Icons.Outlined.Edit,
            leadingIcon = icon,
        ) { onNavigate(Routes.entry(kind, entry.id)) }
    }
}

/** Main line of an entry: job title, school or language name. */
private fun entryHeadline(entry: ProfileEntry): String? =
    with(entry.data) { listOf(title, institution, name).firstOrNull { !it.isNullOrBlank() } }

@Composable
private fun entrySubtitle(entry: ProfileEntry): String = with(entry.data) {
    if (entry.kind == ProfileEntry.LANGUAGE) {
        stringResource(R.string.language_levels_short, oral ?: 0, written ?: 0)
    } else {
        listOf(company, field, achievement).firstOrNull { !it.isNullOrBlank() }.orEmpty()
    }
}
