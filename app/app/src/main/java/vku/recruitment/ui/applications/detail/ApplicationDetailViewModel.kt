package vku.recruitment.ui.applications.detail

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import vku.recruitment.data.models.Application
import vku.recruitment.data.repository.ApplicationRepository
import vku.recruitment.ui.base.BaseViewModel

class ApplicationDetailViewModel(
    private val applicationRepository: ApplicationRepository,
) : BaseViewModel() {

    private val _application = MutableStateFlow<Application?>(null)
    val application: StateFlow<Application?> = _application.asStateFlow()

    fun loadApplication(id: Long) = launch {
        _application.value = applicationRepository.getApplication(id)
    }

    /** Accept or decline the interview invitation (RS-06). Ignored while a request is running. */
    fun respondInterview(id: Long, response: String) {
        if (loading.value) return
        launch { _application.value = applicationRepository.respondInterview(id, response) }
    }
}
