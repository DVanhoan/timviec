package vku.recruitment.ui.messages

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel
import vku.recruitment.R
import vku.recruitment.data.models.Conversation
import vku.recruitment.extension.timeAgo
import vku.recruitment.ui.components.Avatar
import vku.recruitment.ui.components.ConfirmSheet
import vku.recruitment.ui.components.Empty
import vku.recruitment.ui.components.ErrorText
import vku.recruitment.ui.components.Screen
import vku.recruitment.ui.navigation.Routes
import vku.recruitment.ui.theme.AppDimens
import vku.recruitment.ui.theme.JobspotColors

private const val DIVIDER_ALPHA = 0.5f

@Composable
fun MessagesScreen(
    vm: MessagesViewModel = koinViewModel(),
    onNavigate: (String) -> Unit,
    bottomBar: @Composable () -> Unit = {},
) {
    val conversations by vm.conversations.collectAsStateWithLifecycle()
    val loading by vm.loading.collectAsStateWithLifecycle()
    val error by vm.error.collectAsStateWithLifecycle()
    var query by rememberSaveable { mutableStateOf("") }
    var hiding by remember { mutableStateOf<Conversation?>(null) }
    val fallbackName = stringResource(R.string.messages_unknown_user)

    Screen(
        stringResource(R.string.nav_messages),
        actions = {
            IconButton(onClick = { onNavigate(Routes.COMMUNITY) }) {
                Icon(Icons.Outlined.Edit, stringResource(R.string.messages_new), tint = JobspotColors.Orange)
            }
        },
        bottom = bottomBar,
    ) {
        SearchField(query) { query = it }
        ErrorText(error)

        val filtered = conversations.filter { it.peer?.name.orEmpty().contains(query, ignoreCase = true) }
        if (filtered.isEmpty() && !loading) {
            Empty(
                title = stringResource(R.string.messages_empty_title),
                subtitle = stringResource(R.string.messages_empty_subtitle),
                art = R.drawable.empty_messages_art,
                action = stringResource(R.string.messages_start),
            ) { onNavigate(Routes.COMMUNITY) }
        }
        filtered.forEach { conversation ->
            ConversationRow(
                conversation = conversation,
                peerName = conversation.peer?.name?.ifBlank { null } ?: fallbackName,
                onOpen = { onNavigate(Routes.chat(conversation.id)) },
                onLongPress = { hiding = conversation },
            )
            HorizontalDivider(color = JobspotColors.Border.copy(alpha = DIVIDER_ALPHA))
        }
    }

    hiding?.let { conversation ->
        ConfirmSheet(
            title = stringResource(R.string.messages_hide_title),
            description = stringResource(R.string.messages_hide_description),
            dismiss = { hiding = null },
            confirm = {
                vm.hideConversation(conversation.id)
                hiding = null
            },
            button = stringResource(R.string.messages_hide),
        )
    }
}

@Composable
private fun SearchField(query: String, onChange: (String) -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().height(AppDimens.ControlHeight),
        shape = RoundedCornerShape(AppDimens.RadiusMd),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = AppDimens.ElevationSm,
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = AppDimens.SpaceLg),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.search_gap)),
        ) {
            Icon(Icons.Outlined.Search, contentDescription = null, tint = JobspotColors.Subtle)
            TextField(
                value = query,
                onValueChange = onChange,
                placeholder = {
                    Text(stringResource(R.string.messages_search), style = MaterialTheme.typography.bodyMedium, color = JobspotColors.Subtle)
                },
                modifier = Modifier.fillMaxWidth(),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                ),
                singleLine = true,
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ConversationRow(
    conversation: Conversation,
    peerName: String,
    onOpen: () -> Unit,
    onLongPress: () -> Unit,
) {
    val last = conversation.lastMessage
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(onClick = onOpen, onLongClick = onLongPress)
            .padding(vertical = dimensionResource(R.dimen.search_gap)),
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.search_list_gap)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Avatar(name = peerName, size = AppDimens.AvatarMd)
        Column(Modifier.weight(1f)) {
            Text(text = peerName, style = MaterialTheme.typography.titleMedium, color = JobspotColors.Ink)
            Spacer(Modifier.height(dimensionResource(R.dimen.job_card_title_gap)))
            Text(
                text = last?.body?.ifBlank { null } ?: stringResource(R.string.messages_sent_cv),
                maxLines = 1,
                style = MaterialTheme.typography.bodyMedium,
                color = JobspotColors.Muted,
            )
        }
        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.date_sheet_gap)),
        ) {
            Text(
                text = timeAgo(last?.createdAt ?: conversation.updatedAt.orEmpty()),
                style = MaterialTheme.typography.bodySmall,
                color = JobspotColors.Subtle,
            )
            if (conversation.unreadCount > 0) UnreadBadge(conversation.unreadCount)
        }
    }
}

@Composable
private fun UnreadBadge(count: Int) {
    Surface(shape = CircleShape, color = JobspotColors.Orange, modifier = Modifier.size(dimensionResource(R.dimen.icon_small))) {
        Box(contentAlignment = Alignment.Center) {
            Text(text = count.toString(), style = MaterialTheme.typography.labelSmall, color = JobspotColors.OnPrimary)
        }
    }
}
