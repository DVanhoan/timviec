package vku.recruitment.data.repository

import vku.recruitment.data.models.Conversation
import vku.recruitment.data.models.Message
import vku.recruitment.data.models.Page
import vku.recruitment.data.models.SendMessageRequest
import vku.recruitment.data.source.remote.ConversationRemoteDataSource

/** Chats with employers. */
interface MessageRepository {
    suspend fun getConversations(): List<Conversation>

    /** Opens (or reuses) the thread with [userId]. */
    suspend fun startConversation(userId: Long): Conversation

    /** Hides the thread until a new message arrives. */
    suspend fun hideConversation(id: Long)

    /** Newest first, 50 per page; [search] filters by text. */
    suspend fun getMessages(conversationId: Long, page: Int = 1, search: String = ""): Page<Message>
    suspend fun sendText(conversationId: Long, text: String): Message
    suspend fun sendResume(conversationId: Long, resumeId: Long): Message
}

class MessageRepositoryImpl(
    private val dataSource: ConversationRemoteDataSource,
) : MessageRepository {

    override suspend fun getConversations() = dataSource.getConversations()

    override suspend fun startConversation(userId: Long) = dataSource.start(userId)

    override suspend fun hideConversation(id: Long) = dataSource.hide(id)

    override suspend fun getMessages(conversationId: Long, page: Int, search: String): Page<Message> {
        val query = buildMap {
            put(QUERY_PAGE, page.toString())
            if (search.isNotBlank()) put(QUERY_SEARCH, search)
        }
        return dataSource.getMessages(conversationId, query)
    }

    override suspend fun sendText(conversationId: Long, text: String) =
        dataSource.send(conversationId, SendMessageRequest(body = text))

    override suspend fun sendResume(conversationId: Long, resumeId: Long) =
        dataSource.send(conversationId, SendMessageRequest(resumeId = resumeId))

    private companion object {
        const val QUERY_PAGE = "page"
        const val QUERY_SEARCH = "q"
    }
}
