package vku.recruitment.ui.job.match

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import vku.recruitment.data.models.JobMatch
import vku.recruitment.data.repository.JobRepository
import vku.recruitment.ui.base.BaseViewModel

class MatchViewModel(
    private val jobRepository: JobRepository,
) : BaseViewModel() {

    private val _match = MutableStateFlow<JobMatch?>(null)
    val match: StateFlow<JobMatch?> = _match.asStateFlow()

    fun loadMatch(jobId: Long) = launch {
        _match.value = jobRepository.getMatch(jobId)
    }
}
