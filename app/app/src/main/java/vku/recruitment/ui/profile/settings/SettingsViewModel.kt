package vku.recruitment.ui.profile.settings

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import vku.recruitment.data.local.Session
import vku.recruitment.data.repository.AuthRepository
import vku.recruitment.data.repository.UserRepository
import vku.recruitment.ui.base.BaseViewModel

/** The switches on the settings screen. */
data class SettingsForm(
    val notifications: Boolean = true,
    val darkMode: Boolean = false,
    val discoverable: Boolean = false,
)

class SettingsViewModel(
    private val userRepository: UserRepository,
    private val authRepository: AuthRepository,
    private val session: Session,
) : BaseViewModel() {

    private val _form = MutableStateFlow(SettingsForm(darkMode = session.dark))
    val form: StateFlow<SettingsForm> = _form.asStateFlow()

    private val _saved = MutableStateFlow(false)
    val saved: StateFlow<Boolean> = _saved.asStateFlow()

    init {
        launch {
            val user = userRepository.getCurrentUser()
            _form.value = _form.value.copy(
                notifications = user.preferences?.notifications ?: true,
                discoverable = user.discoverable,
            )
        }
    }

    /**
     * Applies a switch straight away and saves it in the background. Dark mode switches the
     * running app at once (through [onThemeChanged]) and is remembered on this device even if
     * the server cannot be reached.
     */
    fun update(form: SettingsForm, onThemeChanged: (Boolean) -> Unit) {
        val before = _form.value
        _form.value = form
        _saved.value = false
        if (form.darkMode != before.darkMode) {
            session.dark = form.darkMode
            onThemeChanged(form.darkMode)
        }
        launch {
            if (form.notifications != before.notifications || form.darkMode != before.darkMode) {
                userRepository.updatePreferences(form.notifications, form.darkMode)
            }
            if (form.discoverable != before.discoverable) userRepository.updateDiscoverable(form.discoverable)
            _saved.value = true
        }
    }

    fun logout(onLoggedOut: () -> Unit) = launch {
        authRepository.logout()
        onLoggedOut()
    }
}
