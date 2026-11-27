package vku.recruitment.ui.messages

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import vku.recruitment.data.models.Conversation
import vku.recruitment.data.repository.MessageRepository
import vku.recruitment.ui.base.BaseViewModel

class MessagesViewModel(
    private val messageRepository: MessageRepository,
) : BaseViewModel() {

    private val _conversations = MutableStateFlow<List<Conversation>>(emptyList())
    val conversations: StateFlow<List<Conversation>> = _conversations.asStateFlow()

    init {
        loadConversations()
    }

    fun loadConversations() = launch {
        _conversations.value = messageRepository.getConversations()
    }

    fun hideConversation(id: Long) = launch {
        messageRepository.hideConversation(id)
        _conversations.update { list -> list.filterNot { it.id == id } }
    }
}
