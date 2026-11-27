package vku.recruitment.data.source.remote

import com.google.gson.Gson
import vku.recruitment.data.models.AppNotification
import vku.recruitment.data.models.Page

interface NotificationRemoteDataSource {
    suspend fun getNotifications(page: Int): Page<AppNotification>
    suspend fun markRead(id: Long)
    suspend fun markAllRead()
    suspend fun delete(id: Long)
}

class NotificationRemoteDataSourceImpl(
    private val api: ApiService,
    private val gson: Gson,
) : NotificationRemoteDataSource {

    override suspend fun getNotifications(page: Int) = safeApiCall(gson) { api.getNotifications(page) }

    override suspend fun markRead(id: Long) {
        safeApiCall(gson) { api.markNotificationRead(id) }
    }

    override suspend fun markAllRead() = safeApiCall(gson) { api.markAllNotificationsRead().requireSuccess() }

    override suspend fun delete(id: Long) = safeApiCall(gson) { api.deleteNotification(id).requireSuccess() }
}
