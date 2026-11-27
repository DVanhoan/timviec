package vku.recruitment.ui.notifications

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel
import vku.recruitment.R
import vku.recruitment.data.models.AppNotification
import vku.recruitment.extension.timeAgo
import vku.recruitment.ui.components.Avatar
import vku.recruitment.ui.components.Empty
import vku.recruitment.ui.components.ErrorText
import vku.recruitment.ui.components.Paging
import vku.recruitment.ui.components.Screen
import vku.recruitment.ui.navigation.Routes
import vku.recruitment.ui.theme.AppDimens
import vku.recruitment.ui.theme.JobspotColors

/** Screen a notification opens, from its type. */
private fun AppNotification.route(): String {
    val target = targetId ?: 0
    return when (type) {
        AppNotification.TYPE_APPLICATION -> Routes.application(target)
        AppNotification.TYPE_CONVERSATION -> Routes.chat(target)
        AppNotification.TYPE_INVITATION, AppNotification.TYPE_JOB -> Routes.job(target)
        else -> Routes.SEARCH
    }
}

private const val UNREAD_RIM_ALPHA = 0.45f

@Composable
fun NotificationsScreen(
    vm: NotificationsViewModel = koinViewModel(),
    onNavigate: (String) -> Unit,
    onBack: () -> Unit,
) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val loading by vm.loading.collectAsStateWithLifecycle()
    val error by vm.error.collectAsStateWithLifecycle()

    Screen(
        stringResource(R.string.home_notifications),
        onBack,
        actions = {
            TextButton(onClick = vm::markAllAsRead) {
                Text(stringResource(R.string.notifications_read_all), color = JobspotColors.Orange, fontWeight = FontWeight.Bold)
            }
        },
    ) {
        ErrorText(error)
        if (state.notifications.isEmpty() && !loading) {
            Empty(
                title = stringResource(R.string.notifications_empty_title),
                subtitle = stringResource(R.string.notifications_empty_subtitle),
                art = R.drawable.empty_notifications_art,
            )
        }
        state.notifications.forEach { notification ->
            NotificationCard(
                notification = notification,
                onOpen = { vm.markAsRead(notification) { onNavigate(notification.route()) } },
                onDelete = { vm.delete(notification.id) },
            )
        }
        Paging(state.page, state.lastPage) { vm.load(it) }
    }
}

@Composable
private fun NotificationCard(notification: AppNotification, onOpen: () -> Unit, onDelete: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onOpen),
        shape = RoundedCornerShape(AppDimens.RadiusLg),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            if (notification.isUnread) dimensionResource(R.dimen.unread_border) else AppDimens.Border,
            if (notification.isUnread) JobspotColors.BrandText.copy(alpha = UNREAD_RIM_ALPHA) else JobspotColors.Border,
        ),
        shadowElevation = AppDimens.ElevationSm,
    ) {
        Row(
            modifier = Modifier.padding(AppDimens.SpaceLg),
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.search_list_gap)),
            verticalAlignment = Alignment.Top,
        ) {
            Avatar(name = notification.title, size = dimensionResource(R.dimen.notification_avatar))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.date_sheet_gap)),
            ) {
                Text(text = notification.title, style = MaterialTheme.typography.titleMedium, color = JobspotColors.Ink)
                Text(text = notification.body.orEmpty(), style = MaterialTheme.typography.bodyMedium, color = JobspotColors.Muted)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = timeAgo(notification.createdAt.orEmpty()),
                        style = MaterialTheme.typography.bodySmall,
                        color = JobspotColors.Subtle,
                    )
                    TextButton(onClick = onDelete, contentPadding = PaddingValues()) {
                        Text(
                            text = stringResource(R.string.action_delete),
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = JobspotColors.Red,
                        )
                    }
                }
            }
        }
    }
}
