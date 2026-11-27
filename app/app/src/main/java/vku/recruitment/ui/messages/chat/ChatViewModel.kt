package vku.recruitment.ui.messages.chat

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import vku.recruitment.data.local.CachedFile
import vku.recruitment.data.models.Message
import vku.recruitment.data.models.Resume
import vku.recruitment.data.repository.MessageRepository
import vku.recruitment.data.repository.ResumeRepository
import vku.recruitment.data.repository.UserRepository
import vku.recruitment.ui.base.BaseViewModel

data class ChatUiState(
    /** Oldest first, ready to show top to bottom. */
    val messages: List<Message> = emptyList(),
    val page: Int = 1,
    val lastPage: Int = 1,
    val myUserId: Long = 0,
    /** CVs the candidate can share; only analysed ones. */
    val resumes: List<Resume> = emptyList(),
)

class ChatViewModel(
    private val messageRepository: MessageRepository,
    private val resumeRepository: ResumeRepository,
    private val userRepository: UserRepository,
) : BaseViewModel() {

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    init {
        launch(showLoading = false, reportErrors = false) {
            val me = userRepository.getCurrentUser()
            _uiState.update { it.copy(myUserId = me.id) }
        }
    }

    /** [quiet] is for the background refresh: no spinner, no error on a dropped poll. */
    fun loadMessages(conversationId: Long, page: Int = 1, search: String = "", quiet: Boolean = false) =
        launch(showLoading = !quiet, reportErrors = !quiet) {
            val result = messageRepository.getMessages(conversationId, page, search)
            _uiState.update { it.copy(messages = result.data.reversed(), page = page, lastPage = result.lastPage) }
        }

    fun sendText(conversationId: Long, text: String, onSent: () -> Unit) {
        if (text.isBlank()) return
        launch {
            messageRepository.sendText(conversationId, text)
            onSent()
            loadMessages(conversationId)
        }
    }

    fun loadResumes() = launch {
        val ready = resumeRepository.getResumes().filter { it.isReady }
        _uiState.update { it.copy(resumes = ready) }
    }

    fun sendResume(conversationId: Long, resumeId: Long, onSent: () -> Unit) = launch {
        messageRepository.sendResume(conversationId, resumeId)
        onSent()
        loadMessages(conversationId)
    }

    /** Downloads a CV shared in the chat, then hands it to [open]. */
    fun openResume(message: Message, open: (CachedFile) -> Unit) {
        val resumeId = message.resumeId ?: return
        launch { open(resumeRepository.downloadToCache(resumeId, message.resumeFilename.orEmpty())) }
    }
}
