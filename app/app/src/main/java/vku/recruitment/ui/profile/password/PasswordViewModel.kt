package vku.recruitment.ui.profile.password

import vku.recruitment.data.repository.UserRepository
import vku.recruitment.ui.base.BaseViewModel

class PasswordViewModel(
    private val userRepository: UserRepository,
) : BaseViewModel() {

    fun updatePassword(old: String, new: String, confirmation: String, onUpdated: () -> Unit) = launch {
        userRepository.updatePassword(old, new, confirmation)
        onUpdated()
    }
}
