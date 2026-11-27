package vku.recruitment.ui.auth.forgot

import vku.recruitment.R
import vku.recruitment.data.repository.AuthRepository
import vku.recruitment.ui.base.BaseViewModel
import vku.recruitment.utils.UiText

class ForgotViewModel(
    private val authRepository: AuthRepository,
) : BaseViewModel() {

    /** Sends the reset code to [email]; [onSent] gets the trimmed address. */
    fun requestReset(email: String, onSent: (String) -> Unit) {
        val address = email.trim()
        if (address.isBlank()) {
            showError(UiText.Res(R.string.forgot_email_required))
            return
        }
        if (loading.value) return
        launch {
            authRepository.forgotPassword(address)
            onSent(address)
        }
    }
}
