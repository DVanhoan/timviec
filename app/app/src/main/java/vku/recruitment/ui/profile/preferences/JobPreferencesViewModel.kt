package vku.recruitment.ui.profile.preferences

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import vku.recruitment.data.models.JobPreferences
import vku.recruitment.data.repository.UserRepository
import vku.recruitment.ui.base.BaseViewModel

class JobPreferencesViewModel(
    private val userRepository: UserRepository,
) : BaseViewModel() {

    /** The saved preferences as a form; null while loading. */
    private val _form = MutableStateFlow<JobPreferencesForm?>(null)
    val form: StateFlow<JobPreferencesForm?> = _form.asStateFlow()

    private val _saved = MutableStateFlow(false)
    /** True right after a successful save, to show a confirmation. */
    val saved: StateFlow<Boolean> = _saved.asStateFlow()

    fun load() = launch(onError = { _form.value = JobPreferencesForm() }) {
        _form.value = JobPreferencesForm.from(userRepository.getJobPreferences())
    }

    fun save(form: JobPreferencesForm) {
        if (loading.value) return
        _saved.value = false
        launch {
            _form.value = JobPreferencesForm.from(userRepository.updateJobPreferences(form.toPreferences()))
            _saved.value = true
        }
    }
}

/** What the candidate is looking for (docs/ba/08-recruitment.md, RS-07), as edited on screen. */
data class JobPreferencesForm(
    /** Comma-separated. */
    val roles: String = "",
    /** Comma-separated. */
    val locations: String = "",
    val employmentTypes: Set<String> = emptySet(),
    val workplaces: Set<String> = emptySet(),
    val salaryMin: String = "",
    val alert: Boolean = false,
) {
    /** Text fields become lists; at most [MAX_ITEMS] entries each, like the API allows. */
    fun toPreferences() = JobPreferences(
        roles = split(roles),
        locations = split(locations),
        employmentTypes = employmentTypes.toList(),
        workplaces = workplaces.toList(),
        salaryMin = salaryMin.toIntOrNull()?.takeIf { it > 0 },
        alert = alert,
    )

    companion object {
        private const val MAX_ITEMS = 5
        private const val MIN_LENGTH = 2
        private const val SEPARATOR = ", "

        private fun split(text: String) =
            text.split(',').map { it.trim() }.filter { it.length >= MIN_LENGTH }.distinct().take(MAX_ITEMS)

        fun from(preferences: JobPreferences) = JobPreferencesForm(
            roles = preferences.roles.joinToString(SEPARATOR),
            locations = preferences.locations.joinToString(SEPARATOR),
            employmentTypes = preferences.employmentTypes.toSet(),
            workplaces = preferences.workplaces.toSet(),
            salaryMin = preferences.salaryMin?.toString().orEmpty(),
            alert = preferences.alert,
        )
    }
}
