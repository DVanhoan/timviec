package vku.recruitment.ui.profile

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import vku.recruitment.data.models.Profile
import vku.recruitment.data.repository.ProfileRepository
import vku.recruitment.ui.base.BaseViewModel

class ProfileViewModel(
    private val profileRepository: ProfileRepository,
) : BaseViewModel() {

    private val _profile = MutableStateFlow<Profile?>(null)
    val profile: StateFlow<Profile?> = _profile.asStateFlow()

    fun loadProfile() = launch {
        _profile.value = profileRepository.getProfile()
    }
}
