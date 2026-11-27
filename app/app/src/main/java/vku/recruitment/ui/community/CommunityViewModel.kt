package vku.recruitment.ui.community

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import vku.recruitment.data.models.Company
import vku.recruitment.data.models.Post
import vku.recruitment.data.repository.CompanyRepository
import vku.recruitment.data.repository.PostRepository
import vku.recruitment.ui.base.BaseViewModel

data class CommunityUiState(
    val posts: List<Post> = emptyList(),
    val companies: List<Company> = emptyList(),
    val page: Int = 1,
    val lastPage: Int = 1,
)

class CommunityViewModel(
    private val postRepository: PostRepository,
    private val companyRepository: CompanyRepository,
) : BaseViewModel() {

    private val _uiState = MutableStateFlow(CommunityUiState())
    val uiState: StateFlow<CommunityUiState> = _uiState.asStateFlow()

    fun loadPosts(page: Int = 1) = launch {
        val result = postRepository.getPosts(page)
        _uiState.update { it.copy(posts = result.data, page = page, lastPage = result.lastPage) }
    }

    fun loadCompanies(page: Int = 1) = launch {
        val result = companyRepository.getCompanies(page)
        _uiState.update { it.copy(companies = result.data, page = page, lastPage = result.lastPage) }
    }

    fun toggleLike(post: Post) = launch(showLoading = false) {
        postRepository.setLiked(post.id, !post.liked)
        val delta = if (post.liked) -1 else 1
        val updated = post.copy(likedCount = if (post.liked) 0 else 1, likesCount = post.likesCount + delta)
        _uiState.update { state -> state.copy(posts = state.posts.map { if (it.id == post.id) updated else it }) }
    }

    fun toggleFollow(company: Company) = launch(showLoading = false) {
        companyRepository.setFollowing(company.id, !company.following)
        val delta = if (company.following) -1 else 1
        val updated = company.copy(following = !company.following, followersCount = company.followersCount + delta)
        _uiState.update { state -> state.copy(companies = state.companies.map { if (it.id == company.id) updated else it }) }
    }
}
