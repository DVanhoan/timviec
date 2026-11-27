package vku.recruitment.ui.community.company

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import vku.recruitment.data.models.Company
import vku.recruitment.data.models.CompanyPhoto
import vku.recruitment.data.models.Job
import vku.recruitment.data.models.Post
import vku.recruitment.data.repository.CompanyRepository
import vku.recruitment.data.repository.JobRepository
import vku.recruitment.data.repository.MessageRepository
import vku.recruitment.data.repository.PostRepository
import vku.recruitment.ui.base.BaseViewModel
import vku.recruitment.utils.FilterKeys

data class CompanyDetailUiState(
    val company: Company? = null,
    val photos: List<CompanyPhoto> = emptyList(),
    val posts: List<Post> = emptyList(),
    val jobs: List<Job> = emptyList(),
    val postsPage: Int = 1,
    val postsLastPage: Int = 1,
    val jobsPage: Int = 1,
    val jobsLastPage: Int = 1,
)

class CompanyDetailViewModel(
    private val companyRepository: CompanyRepository,
    private val postRepository: PostRepository,
    private val jobRepository: JobRepository,
    private val messageRepository: MessageRepository,
) : BaseViewModel() {

    private val _uiState = MutableStateFlow(CompanyDetailUiState())
    val uiState: StateFlow<CompanyDetailUiState> = _uiState.asStateFlow()

    fun loadCompany(id: Long) = launch {
        val company = companyRepository.getCompany(id)
        val photos = companyRepository.getPhotos(id)
        _uiState.update { it.copy(company = company, photos = photos) }
    }

    fun loadPosts(id: Long, page: Int = 1) = launch {
        val result = postRepository.getCompanyPosts(id, page)
        _uiState.update { it.copy(posts = result.data, postsPage = page, postsLastPage = result.lastPage) }
    }

    fun loadJobs(id: Long, page: Int = 1) = launch {
        val result = jobRepository.searchJobs(mapOf(FilterKeys.COMPANY_ID to id.toString()), page)
        _uiState.update { it.copy(jobs = result.data, jobsPage = page, jobsLastPage = result.lastPage) }
    }

    fun toggleFollow() {
        val company = _uiState.value.company ?: return
        launch(showLoading = false) {
            companyRepository.setFollowing(company.id, !company.following)
            _uiState.update { it.copy(company = companyRepository.getCompany(company.id)) }
        }
    }

    fun startChat(onChatReady: (Long) -> Unit) {
        val company = _uiState.value.company ?: return
        launch { onChatReady(messageRepository.startConversation(company.userId).id) }
    }
}
