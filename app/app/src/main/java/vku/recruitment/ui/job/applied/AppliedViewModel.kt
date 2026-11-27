package vku.recruitment.ui.job.applied

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import vku.recruitment.data.models.Job
import vku.recruitment.data.repository.JobRepository
import vku.recruitment.ui.base.BaseViewModel

class AppliedViewModel(
    private val jobRepository: JobRepository,
) : BaseViewModel() {

    private val _job = MutableStateFlow<Job?>(null)
    val job: StateFlow<Job?> = _job.asStateFlow()

    fun loadJob(id: Long) = launch {
        _job.value = jobRepository.getJob(id)
    }
}
