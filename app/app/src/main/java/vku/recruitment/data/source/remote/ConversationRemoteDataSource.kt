package vku.recruitment.data.source.remote

import com.google.gson.Gson
import vku.recruitment.data.models.Conversation
import vku.recruitment.data.models.Message
import vku.recruitment.data.models.Page
import vku.recruitment.data.models.SendMessageRequest
import vku.recruitment.data.models.StartConversationRequest

interface ConversationRemoteDataSource {
    suspend fun getConversations(): List<Conversation>

    /** Opens the thread with [userId], or returns the existing one. */
    suspend fun start(userId: Long): Conversation
    suspend fun hide(id: Long)
    suspend fun getMessages(id: Long, query: Map<String, String>): Page<Message>
    suspend fun send(id: Long, request: SendMessageRequest): Message
}

class ConversationRemoteDataSourceImpl(
    private val api: ApiService,
    private val gson: Gson,
) : ConversationRemoteDataSource {

    override suspend fun getConversations() = safeApiCall(gson) { api.getConversations() }

    override suspend fun start(userId: Long): Conversation =
        safeApiCall(gson) { api.startConversation(StartConversationRequest(userId)) }

    override suspend fun hide(id: Long) = safeApiCall(gson) { api.hideConversation(id).requireSuccess() }

    override suspend fun getMessages(id: Long, query: Map<String, String>) =
        safeApiCall(gson) { api.getMessages(id, query) }

    override suspend fun send(id: Long, request: SendMessageRequest) =
        safeApiCall(gson) { api.sendMessage(id, request) }
}
