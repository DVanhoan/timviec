package vku.recruitment.data.repository

import vku.recruitment.data.models.AppNotification
import vku.recruitment.data.models.Page
import vku.recruitment.data.source.remote.NotificationRemoteDataSource

interface NotificationRepository {
    suspend fun getNotifications(page: Int = 1): Page<AppNotification>
    suspend fun markAsRead(id: Long)
    suspend fun markAllAsRead()
    suspend fun deleteNotification(id: Long)
}

class NotificationRepositoryImpl(
    private val dataSource: NotificationRemoteDataSource,
) : NotificationRepository {

    override suspend fun getNotifications(page: Int) = dataSource.getNotifications(page)

    override suspend fun markAsRead(id: Long) = dataSource.markRead(id)

    override suspend fun markAllAsRead() = dataSource.markAllRead()

    override suspend fun deleteNotification(id: Long) = dataSource.delete(id)
}
