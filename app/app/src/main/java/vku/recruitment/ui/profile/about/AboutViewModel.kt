package vku.recruitment.ui.profile.about

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import vku.recruitment.data.models.User
import vku.recruitment.data.repository.ProfileRepository
import vku.recruitment.ui.base.BaseViewModel

class AboutViewModel(
    private val profileRepository: ProfileRepository,
) : BaseViewModel() {

    private val _user = MutableStateFlow<User?>(null)
    val user: StateFlow<User?> = _user.asStateFlow()

    init {
        launch { _user.value = profileRepository.getProfile().user }
    }

    fun saveSummary(summary: String, onSaved: () -> Unit) {
        val user = _user.value ?: return
        launch {
            _user.value = profileRepository.updateSummary(user.name, summary)
            onSaved()
        }
    }
}
