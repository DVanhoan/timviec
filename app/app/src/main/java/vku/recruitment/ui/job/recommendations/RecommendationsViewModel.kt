package vku.recruitment.ui.job.recommendations

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import vku.recruitment.data.models.Recommendation
import vku.recruitment.data.repository.JobRepository
import vku.recruitment.ui.base.BaseViewModel

class RecommendationsViewModel(
    private val jobRepository: JobRepository,
) : BaseViewModel() {

    private val _recommendations = MutableStateFlow<List<Recommendation>>(emptyList())
    val recommendations: StateFlow<List<Recommendation>> = _recommendations.asStateFlow()

    init {
        loadRecommendations()
    }

    fun loadRecommendations() = launch {
        _recommendations.value = jobRepository.getRecommendations()
    }
}
