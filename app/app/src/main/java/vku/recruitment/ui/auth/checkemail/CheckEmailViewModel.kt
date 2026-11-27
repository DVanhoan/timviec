package vku.recruitment.ui.auth.checkemail

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import vku.recruitment.data.repository.AuthRepository
import vku.recruitment.ui.base.BaseViewModel

class CheckEmailViewModel(
    private val authRepository: AuthRepository,
) : BaseViewModel() {

    private val _codeResent = MutableStateFlow(false)
    /** True after "resend" succeeded, to confirm it on screen. */
    val codeResent: StateFlow<Boolean> = _codeResent.asStateFlow()

    fun resetPassword(email: String, code: String, password: String, confirmation: String, onReset: () -> Unit) {
        if (loading.value) return
        launch {
            authRepository.resetPassword(email, code, password, confirmation)
            onReset()
        }
    }

    fun resendCode(email: String) {
        if (loading.value) return
        _codeResent.value = false
        launch {
            authRepository.forgotPassword(email)
            _codeResent.value = true
        }
    }
}
