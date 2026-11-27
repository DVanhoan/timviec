package vku.recruitment.ui.auth.login

import android.content.Context
import vku.recruitment.data.repository.AuthRepository
import vku.recruitment.ui.auth.requestGoogleIdToken
import vku.recruitment.ui.base.BaseViewModel

class LoginViewModel(
    private val authRepository: AuthRepository,
) : BaseViewModel() {

    fun login(email: String, password: String, remember: Boolean, onSignedIn: () -> Unit) {
        if (loading.value) return
        launch {
            authRepository.login(email, password, remember)
            onSignedIn()
        }
    }

    /** [context] must be an Activity context (the Google picker is a dialog). */
    fun loginWithGoogle(context: Context, onSignedIn: () -> Unit) {
        if (loading.value) return
        launch {
            val idToken = requestGoogleIdToken(context) ?: return@launch
            authRepository.loginWithGoogle(idToken)
            onSignedIn()
        }
    }
}
