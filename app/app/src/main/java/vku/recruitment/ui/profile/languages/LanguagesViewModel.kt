package vku.recruitment.ui.profile.languages

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import vku.recruitment.data.models.ProfileEntry
import vku.recruitment.data.repository.ProfileRepository
import vku.recruitment.ui.base.BaseViewModel

class LanguagesViewModel(
    private val profileRepository: ProfileRepository,
) : BaseViewModel() {

    /** Language entries; null until loaded. */
    private val _languages = MutableStateFlow<List<ProfileEntry>?>(null)
    val languages: StateFlow<List<ProfileEntry>?> = _languages.asStateFlow()

    fun load() = launch {
        _languages.value = profileRepository.getProfile().entriesOf(ProfileEntry.LANGUAGE)
    }

    fun delete(id: Long, onDeleted: () -> Unit) = launch {
        profileRepository.deleteEntry(id)
        _languages.update { list -> list?.filterNot { it.id == id } }
        onDeleted()
    }
}
