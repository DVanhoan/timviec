package vku.recruitment.ui.search

import androidx.compose.runtime.snapshots.SnapshotStateMap
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import vku.recruitment.data.repository.JobRepository
import vku.recruitment.ui.base.BaseViewModel
import vku.recruitment.utils.FilterKeys
import vku.recruitment.data.models.Job as JobPost

data class SearchUiState(
    val query: String = "",
    val location: String = "",
    val jobs: List<JobPost> = emptyList(),
    val page: Int = 1,
    val lastPage: Int = 1,
)

/**
 * Job search. The criteria live in the shared filter map, so Home's quick filters and the
 * Filter screen feed into the same search.
 */
class SearchViewModel(
    private val jobRepository: JobRepository,
    private val sharedFilters: SnapshotStateMap<String, String>,
) : BaseViewModel() {

    private val _uiState = MutableStateFlow(
        SearchUiState(
            query = sharedFilters[FilterKeys.QUERY].orEmpty(),
            location = sharedFilters[FilterKeys.LOCATION].orEmpty(),
        ),
    )
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    init {
        search()
    }

    fun onQueryChange(value: String) {
        _uiState.update { it.copy(query = value) }
        setFilter(FilterKeys.QUERY, value, debounce = true)
    }

    fun onLocationChange(value: String) {
        _uiState.update { it.copy(location = value) }
        setFilter(FilterKeys.LOCATION, value, debounce = true)
    }

    /** Quick chips: a keyword or an employment type. */
    fun applyKeyword(value: String) {
        _uiState.update { it.copy(query = value) }
        setFilter(FilterKeys.QUERY, value)
    }

    fun applyFullTime() = setFilter(FilterKeys.EMPLOYMENT_TYPE, FilterKeys.FULL_TIME)

    fun clearFilters() {
        sharedFilters.clear()
        _uiState.update { it.copy(query = "", location = "") }
        search()
    }

    fun goToPage(page: Int) = search(page)

    fun toggleSave(job: JobPost) = launch(showLoading = false) {
        val saved = jobRepository.setSaved(job.id, !job.saved)
        _uiState.update { state ->
            state.copy(jobs = state.jobs.map { if (it.id == job.id) it.copy(saved = saved) else it })
        }
    }

    private fun setFilter(key: String, value: String, debounce: Boolean = false) {
        sharedFilters[key] = value
        search(debounce = debounce)
    }

    /** Runs a search; a newer search cancels the one still running. */
    private fun search(page: Int = 1, debounce: Boolean = false) {
        searchJob?.cancel()
        searchJob = launch {
            if (debounce) delay(TYPING_DELAY_MS)
            val result = jobRepository.searchJobs(sharedFilters.toMap(), page)
            _uiState.update { it.copy(jobs = result.data, page = page, lastPage = result.lastPage) }
        }
    }

    private companion object {
        const val TYPING_DELAY_MS = 300L
    }
}
