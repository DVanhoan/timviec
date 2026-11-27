package vku.recruitment.ui.profile.edit

import android.net.Uri
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import vku.recruitment.data.models.ProfileInfoRequest
import vku.recruitment.data.models.User
import vku.recruitment.data.repository.ProfileRepository
import vku.recruitment.ui.base.BaseViewModel

class ProfileEditViewModel(
    private val profileRepository: ProfileRepository,
) : BaseViewModel() {

    private val _user = MutableStateFlow<User?>(null)
    val user: StateFlow<User?> = _user.asStateFlow()

    init {
        launch { _user.value = profileRepository.getProfile().user }
    }

    fun uploadAvatar(uri: Uri) = launch {
        _user.value = profileRepository.uploadAvatar(uri)
    }

    fun save(form: ProfileForm, onSaved: () -> Unit) = launch {
        profileRepository.updateInfo(
            ProfileInfoRequest(
                name = form.name,
                phone = form.phone,
                location = form.location,
                dateOfBirth = form.birthDate.ifBlank { null },
                gender = form.gender,
            ),
        )
        onSaved()
    }
}

/** Editable copy of the personal info. */
data class ProfileForm(
    val name: String = "",
    val phone: String = "",
    val location: String = "",
    val birthDate: String = "",
    val gender: String = GENDER_UNDISCLOSED,
) {
    companion object {
        const val GENDER_UNDISCLOSED = "undisclosed"

        fun from(user: User) = ProfileForm(
            name = user.name,
            phone = user.phone.orEmpty(),
            location = user.location.orEmpty(),
            birthDate = user.dateOfBirth.orEmpty().take(10),
            gender = user.gender ?: GENDER_UNDISCLOSED,
        )
    }
}
