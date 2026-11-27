package vku.recruitment.ui.profile.languages

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel
import vku.recruitment.R
import vku.recruitment.data.models.ProfileEntry
import vku.recruitment.ui.components.Action
import vku.recruitment.ui.components.ConfirmSheet
import vku.recruitment.ui.components.ErrorText
import vku.recruitment.ui.components.Panel
import vku.recruitment.ui.components.Screen
import vku.recruitment.ui.navigation.Routes
import vku.recruitment.ui.theme.AppDimens

@Composable
fun LanguagesScreen(
    vm: LanguagesViewModel = koinViewModel(),
    onNavigate: (String) -> Unit,
    onBack: () -> Unit,
) {
    val languages by vm.languages.collectAsStateWithLifecycle()
    val error by vm.error.collectAsStateWithLifecycle()
    var deleting by remember { mutableStateOf<ProfileEntry?>(null) }
    val addLanguage = { onNavigate(Routes.entry(ProfileEntry.LANGUAGE)) }

    LaunchedEffect(Unit) { vm.load() }

    Screen(
        stringResource(R.string.entry_language),
        onBack,
        actions = { TextButton(onClick = addLanguage) { Text(stringResource(R.string.action_add)) } },
    ) {
        ErrorText(error)
        languages?.let { list ->
            if (list.isEmpty()) {
                Text(stringResource(R.string.languages_empty))
                Action(stringResource(R.string.languages_add), addLanguage)
            }
            list.forEach { entry ->
                LanguageCard(
                    entry = entry,
                    onOpen = { onNavigate(Routes.entry(ProfileEntry.LANGUAGE, entry.id)) },
                    onDelete = { deleting = entry },
                )
            }
        }
        Action(stringResource(R.string.action_done), onBack)
    }

    deleting?.let { entry ->
        ConfirmSheet(
            title = stringResource(R.string.languages_delete_title, entry.data.name.orEmpty()),
            description = stringResource(R.string.languages_delete_description),
            dismiss = { deleting = null },
            confirm = { vm.delete(entry.id) { deleting = null } },
            button = stringResource(R.string.action_delete),
        )
    }
}

@Composable
private fun LanguageCard(entry: ProfileEntry, onOpen: () -> Unit, onDelete: () -> Unit) {
    val data = entry.data
    Panel {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(
                Modifier.weight(1f).clickable(onClick = onOpen),
                verticalArrangement = Arrangement.spacedBy(AppDimens.SpaceSm),
            ) {
                val name = data.name.orEmpty()
                Text(
                    if (data.firstLanguage == true) stringResource(R.string.languages_native, name) else name,
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(stringResource(R.string.languages_oral, data.oral ?: 0), style = MaterialTheme.typography.bodyMedium)
                Text(stringResource(R.string.languages_written, data.written ?: 0), style = MaterialTheme.typography.bodyMedium)
            }
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Outlined.DeleteOutline,
                    stringResource(R.string.languages_delete),
                    tint = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}
