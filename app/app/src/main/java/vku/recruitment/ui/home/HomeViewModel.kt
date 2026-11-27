package vku.recruitment.ui.home

import androidx.compose.runtime.snapshots.SnapshotStateMap
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import vku.recruitment.data.models.Dashboard
import vku.recruitment.data.models.Job
import vku.recruitment.data.models.User
import vku.recruitment.data.repository.JobRepository
import vku.recruitment.data.repository.UserRepository
import vku.recruitment.ui.base.BaseViewModel
import vku.recruitment.utils.FilterKeys

data class HomeUiState(
    val user: User? = null,
    val dashboard: Dashboard? = null,
    val recentJobs: List<Job> = emptyList(),
)

class HomeViewModel(
    private val jobRepository: JobRepository,
    private val userRepository: UserRepository,
    private val sharedFilters: SnapshotStateMap<String, String>,
) : BaseViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    fun loadData() = launch {
        _uiState.value = HomeUiState(
            user = userRepository.getCurrentUser(),
            dashboard = jobRepository.getDashboard(),
            recentJobs = jobRepository.getRecentJobs(RECENT_JOBS),
        )
    }

    fun toggleSave(job: Job) = launch(showLoading = false) {
        val saved = jobRepository.setSaved(job.id, !job.saved)
        _uiState.update { state ->
            state.copy(recentJobs = state.recentJobs.map { if (it.id == job.id) it.copy(saved = saved) else it })
        }
    }

    /** Opens Search with a single quick filter (remote, full time…). */
    fun quickFilter(key: String, value: String) {
        sharedFilters.clear()
        sharedFilters[key] = value
    }

    fun showRemote() = quickFilter(FilterKeys.WORKPLACE, FilterKeys.WORKPLACE_REMOTE)
    fun showFullTime() = quickFilter(FilterKeys.EMPLOYMENT_TYPE, FilterKeys.FULL_TIME)
    fun showPartTime() = quickFilter(FilterKeys.EMPLOYMENT_TYPE, FilterKeys.PART_TIME)

    private companion object {
        const val RECENT_JOBS = 5
    }
}
