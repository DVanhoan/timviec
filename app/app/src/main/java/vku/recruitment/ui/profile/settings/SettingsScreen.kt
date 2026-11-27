package vku.recruitment.ui.profile.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PersonSearch
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel
import vku.recruitment.R
import vku.recruitment.ui.components.Action
import vku.recruitment.ui.components.ErrorText
import vku.recruitment.ui.components.Panel
import vku.recruitment.ui.components.Screen
import vku.recruitment.ui.components.Sheet
import vku.recruitment.ui.navigation.Routes
import vku.recruitment.ui.theme.AppDimens
import vku.recruitment.ui.theme.JobspotColors

private const val SWITCH_OFF_TRACK_ALPHA = 0.5f

@Composable
fun SettingsScreen(
    vm: SettingsViewModel = koinViewModel(),
    onThemeChanged: (Boolean) -> Unit = {},
    onNavigate: (String) -> Unit,
    onBack: () -> Unit,
) {
    val form by vm.form.collectAsStateWithLifecycle()
    val saved by vm.saved.collectAsStateWithLifecycle()
    val error by vm.error.collectAsStateWithLifecycle()
    var confirmLogout by remember { mutableStateOf(false) }

    Screen(stringResource(R.string.settings_title), onBack) {
        SwitchRow(Icons.Outlined.Notifications, stringResource(R.string.settings_notifications), form.notifications, JobspotColors.Green) {
            vm.update(form.copy(notifications = it), onThemeChanged)
        }
        SwitchRow(
            Icons.Outlined.PersonSearch,
            stringResource(R.string.settings_discoverable),
            form.discoverable,
            JobspotColors.Green,
            subtitle = stringResource(R.string.settings_discoverable_hint),
        ) { vm.update(form.copy(discoverable = it), onThemeChanged) }
        SwitchRow(Icons.Outlined.DarkMode, stringResource(R.string.settings_dark_mode), form.darkMode, JobspotColors.PrimaryDark) {
            vm.update(form.copy(darkMode = it), onThemeChanged)
        }
        LinkRow(Icons.Outlined.PersonSearch, stringResource(R.string.recommendations_preferences)) {
            onNavigate(Routes.JOB_PREFERENCES)
        }
        LinkRow(Icons.Outlined.Lock, stringResource(R.string.settings_password)) { onNavigate(Routes.PASSWORD) }
        LinkRow(Icons.AutoMirrored.Outlined.Logout, stringResource(R.string.settings_logout)) { confirmLogout = true }

        ErrorText(error)
        if (saved) Text(stringResource(R.string.settings_saved), color = JobspotColors.Green)
    }

    if (confirmLogout) {
        Sheet(
            title = stringResource(R.string.settings_logout),
            description = stringResource(R.string.settings_logout_confirm),
            dismiss = { confirmLogout = false },
        ) {
            Action(
                text = stringResource(R.string.action_agree),
                onClick = {
                    confirmLogout = false
                    vm.logout { onNavigate(Routes.LOGIN) }
                },
            )
            Action(text = stringResource(R.string.action_cancel_upper), onClick = { confirmLogout = false }, secondary = true)
        }
    }
}

@Composable
private fun SwitchRow(
    icon: ImageVector,
    title: String,
    checked: Boolean,
    checkedColor: Color,
    subtitle: String? = null,
    onChange: (Boolean) -> Unit,
) {
    Panel(onClick = { onChange(!checked) }) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            RowIcon(icon)
            Column(Modifier.weight(1f).padding(start = dimensionResource(R.dimen.search_list_gap))) {
                Text(text = title, style = MaterialTheme.typography.titleMedium, color = JobspotColors.Ink)
                subtitle?.let { Text(text = it, style = MaterialTheme.typography.bodySmall, color = JobspotColors.Muted) }
            }
            Switch(
                checked = checked,
                onCheckedChange = onChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = JobspotColors.OnPrimary,
                    checkedTrackColor = checkedColor,
                    uncheckedThumbColor = JobspotColors.OnPrimary,
                    uncheckedTrackColor = JobspotColors.Subtle.copy(alpha = SWITCH_OFF_TRACK_ALPHA),
                ),
            )
        }
    }
}

@Composable
private fun LinkRow(icon: ImageVector, title: String, onClick: () -> Unit) {
    Panel(onClick = onClick) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            RowIcon(icon)
            Text(
                text = title,
                modifier = Modifier.weight(1f).padding(start = dimensionResource(R.dimen.search_list_gap)),
                style = MaterialTheme.typography.titleMedium,
                color = JobspotColors.Ink,
            )
            Icon(
                imageVector = Icons.Outlined.ChevronRight,
                contentDescription = null,
                tint = JobspotColors.Ink,
                modifier = Modifier.size(dimensionResource(R.dimen.icon_small)),
            )
        }
    }
}

@Composable
private fun RowIcon(icon: ImageVector) {
    Icon(imageVector = icon, contentDescription = null, tint = JobspotColors.Ink, modifier = Modifier.size(AppDimens.IconMd))
}
