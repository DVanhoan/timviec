package vku.recruitment.ui.profile.entry

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import vku.recruitment.data.models.EntryData
import vku.recruitment.data.models.ProfileEntry
import vku.recruitment.data.repository.ProfileRepository
import vku.recruitment.ui.base.BaseViewModel

class EntryEditorViewModel(
    private val profileRepository: ProfileRepository,
) : BaseViewModel() {

    /** The saved entry as a form; an empty form for a new entry. Null while loading. */
    private val _initial = MutableStateFlow<EntryForm?>(null)
    val initial: StateFlow<EntryForm?> = _initial.asStateFlow()

    fun load(id: Long) {
        if (id == 0L) {
            _initial.value = EntryForm()
            return
        }
        launch {
            val entry = profileRepository.getProfile().entries.firstOrNull { it.id == id }
            _initial.value = entry?.let { EntryForm.from(it.data) } ?: EntryForm()
        }
    }

    fun save(id: Long, kind: String, form: EntryForm, onSaved: () -> Unit) = launch {
        profileRepository.saveEntry(id, kind, form.toData(kind))
        onSaved()
    }

    fun delete(id: Long, onDeleted: () -> Unit) = launch {
        profileRepository.deleteEntry(id)
        onDeleted()
    }
}

/** Editable fields of a profile entry. Which ones are shown depends on the kind. */
data class EntryForm(
    val title: String = "",
    val company: String = "",
    val level: String = "",
    val institution: String = "",
    val field: String = "",
    val achievement: String = "",
    val name: String = "",
    val firstLanguage: Boolean = false,
    val oral: Int = DEFAULT_LEVEL,
    val written: Int = DEFAULT_LEVEL,
    val startDate: String = "",
    val endDate: String = "",
    val current: Boolean = false,
    val description: String = "",
) {
    /** Only the fields of [kind] are sent; blank text is left out. */
    fun toData(kind: String): EntryData {
        fun String.orNull() = trim().ifBlank { null }
        val hasPeriod = kind == ProfileEntry.EXPERIENCE || kind == ProfileEntry.EDUCATION
        return when (kind) {
            ProfileEntry.LANGUAGE -> EntryData(name = name.orNull(), firstLanguage = firstLanguage, oral = oral, written = written)
            else -> EntryData(
                title = title.orNull(),
                company = company.orNull(),
                level = level.orNull(),
                institution = institution.orNull(),
                field = field.orNull(),
                achievement = achievement.orNull(),
                startDate = startDate.orNull(),
                endDate = if (hasPeriod && current) null else endDate.orNull(),
                current = if (hasPeriod) current else null,
                description = description.orNull(),
            )
        }
    }

    companion object {
        const val DEFAULT_LEVEL = 5
        const val MAX_LEVEL = 10

        fun from(data: EntryData) = EntryForm(
            title = data.title.orEmpty(),
            company = data.company.orEmpty(),
            level = data.level.orEmpty(),
            institution = data.institution.orEmpty(),
            field = data.field.orEmpty(),
            achievement = data.achievement.orEmpty(),
            name = data.name.orEmpty(),
            firstLanguage = data.firstLanguage ?: false,
            oral = data.oral ?: DEFAULT_LEVEL,
            written = data.written ?: DEFAULT_LEVEL,
            startDate = data.startDate.orEmpty(),
            endDate = data.endDate.orEmpty(),
            current = data.current ?: false,
            description = data.description.orEmpty(),
        )
    }
}
