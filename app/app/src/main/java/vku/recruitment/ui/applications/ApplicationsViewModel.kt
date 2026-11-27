package vku.recruitment.ui.applications

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import vku.recruitment.data.models.Application
import vku.recruitment.data.repository.ApplicationRepository
import vku.recruitment.ui.base.BaseViewModel

class ApplicationsViewModel(
    private val applicationRepository: ApplicationRepository,
) : BaseViewModel() {

    private val _applications = MutableStateFlow<List<Application>>(emptyList())
    val applications: StateFlow<List<Application>> = _applications.asStateFlow()

    init {
        loadApplications()
    }

    fun loadApplications() = launch {
        _applications.value = applicationRepository.getApplications()
    }
}
