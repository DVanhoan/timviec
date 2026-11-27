package vku.recruitment.ui.job.detail

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import vku.recruitment.data.models.Job
import vku.recruitment.data.repository.JobRepository
import vku.recruitment.ui.base.BaseViewModel

class JobDetailViewModel(
    private val jobRepository: JobRepository,
) : BaseViewModel() {

    private val _job = MutableStateFlow<Job?>(null)
    val job: StateFlow<Job?> = _job.asStateFlow()

    fun loadJob(id: Long) = launch {
        _job.value = jobRepository.getJob(id)
    }

    fun toggleSave() {
        val current = _job.value ?: return
        launch(showLoading = false) {
            val saved = jobRepository.setSaved(current.id, !current.saved)
            _job.update { it?.copy(saved = saved) }
        }
    }
}
