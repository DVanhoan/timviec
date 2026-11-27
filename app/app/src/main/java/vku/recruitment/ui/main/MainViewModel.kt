package vku.recruitment.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import vku.recruitment.data.local.Session
import vku.recruitment.data.repository.UserRepository

/** App-wide state: theme, the global snackbar message and the session-expired signal. */
class MainViewModel(
    private val userRepository: UserRepository,
    val session: Session,
    expiredEvent: MutableSharedFlow<Unit>,
) : ViewModel() {

    /** Set when the server rejects the token; the app then goes back to login. */
    val expired = MutableStateFlow(false)
    val dark = MutableStateFlow(session.dark)

    private val _busy = MutableStateFlow(false)
    val busy: StateFlow<Boolean> = _busy.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    init {
        viewModelScope.launch { expiredEvent.collect { expired.value = true } }
    }

    fun setMessage(text: String?) {
        _message.value = text
    }

    /** Checks the saved token by loading the user; throws when it is no longer valid. */
    suspend fun reloadUser() {
        userRepository.getCurrentUser()
        dark.value = session.dark
    }
}
