package vku.recruitment.ui.auth

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import vku.recruitment.BuildConfig
import vku.recruitment.R
import vku.recruitment.utils.UiText
import vku.recruitment.utils.UserFacingException

/**
 * Shows the Google account picker and returns the ID token for the backend, or null when the
 * user closes the picker. [context] must be an Activity context.
 */
suspend fun requestGoogleIdToken(context: Context): String? {
    if (BuildConfig.GOOGLE_WEB_CLIENT_ID.isBlank()) {
        throw UserFacingException(UiText.Res(R.string.google_not_configured))
    }
    val option = GetSignInWithGoogleOption.Builder(BuildConfig.GOOGLE_WEB_CLIENT_ID).build()
    val request = GetCredentialRequest.Builder().addCredentialOption(option).build()
    val credential = try {
        CredentialManager.create(context).getCredential(context, request).credential
    } catch (_: GetCredentialCancellationException) {
        return null
    } catch (e: GetCredentialException) {
        throw UserFacingException(UiText.Res(R.string.google_failed))
    }
    val custom = credential as? CustomCredential ?: throw UserFacingException(UiText.Res(R.string.google_failed))
    return GoogleIdTokenCredential.createFrom(custom.data).idToken
}
