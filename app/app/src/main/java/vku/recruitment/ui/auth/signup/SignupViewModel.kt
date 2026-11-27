package vku.recruitment.ui.auth.signup

import android.content.Context
import vku.recruitment.data.repository.AuthRepository
import vku.recruitment.ui.auth.requestGoogleIdToken
import vku.recruitment.ui.base.BaseViewModel

class SignupViewModel(
    private val authRepository: AuthRepository,
) : BaseViewModel() {

    fun signup(name: String, email: String, password: String, onSignedUp: () -> Unit) {
        if (loading.value) return
        launch {
            authRepository.register(name, email, password)
            onSignedUp()
        }
    }

    /** Google accounts are created on first sign-in, so this is the same call as login. */
    fun signupWithGoogle(context: Context, onSignedUp: () -> Unit) {
        if (loading.value) return
        launch {
            val idToken = requestGoogleIdToken(context) ?: return@launch
            authRepository.loginWithGoogle(idToken)
            onSignedUp()
        }
    }
}
