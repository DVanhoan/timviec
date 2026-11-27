package vku.recruitment.ui.notifications

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import vku.recruitment.data.models.AppNotification
import vku.recruitment.data.repository.NotificationRepository
import vku.recruitment.ui.base.BaseViewModel

data class NotificationsUiState(
    val notifications: List<AppNotification> = emptyList(),
    val page: Int = 1,
    val lastPage: Int = 1,
)

class NotificationsViewModel(
    private val notificationRepository: NotificationRepository,
) : BaseViewModel() {

    private val _uiState = MutableStateFlow(NotificationsUiState())
    val uiState: StateFlow<NotificationsUiState> = _uiState.asStateFlow()

    init {
        load(1)
    }

    fun load(page: Int = _uiState.value.page) = launch {
        val result = notificationRepository.getNotifications(page)
        _uiState.value = NotificationsUiState(result.data, page, result.lastPage)
    }

    fun markAsRead(notification: AppNotification, onRead: () -> Unit) = launch {
        notificationRepository.markAsRead(notification.id)
        onRead()
    }

    fun markAllAsRead() = launch {
        notificationRepository.markAllAsRead()
        load()
    }

    fun delete(id: Long) = launch {
        notificationRepository.deleteNotification(id)
        _uiState.update { state -> state.copy(notifications = state.notifications.filterNot { it.id == id }) }
    }
}
