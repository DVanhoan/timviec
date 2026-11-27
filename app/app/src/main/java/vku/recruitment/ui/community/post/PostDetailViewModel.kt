package vku.recruitment.ui.community.post

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import vku.recruitment.data.models.Comment
import vku.recruitment.data.models.Post
import vku.recruitment.data.repository.PostRepository
import vku.recruitment.ui.base.BaseViewModel

class PostDetailViewModel(
    private val postRepository: PostRepository,
) : BaseViewModel() {

    private val _post = MutableStateFlow<Post?>(null)
    val post: StateFlow<Post?> = _post.asStateFlow()

    private val _comments = MutableStateFlow<List<Comment>>(emptyList())
    val comments: StateFlow<List<Comment>> = _comments.asStateFlow()

    fun load(id: Long) = launch {
        _post.value = postRepository.getPost(id)
        _comments.value = postRepository.getComments(id)
    }

    fun toggleLike() {
        val post = _post.value ?: return
        launch(showLoading = false) {
            postRepository.setLiked(post.id, !post.liked)
            _post.value = postRepository.getPost(post.id)
        }
    }

    fun addComment(postId: Long, text: String, onAdded: () -> Unit) {
        if (text.isBlank()) return
        launch {
            postRepository.addComment(postId, text)
            onAdded()
            _comments.value = postRepository.getComments(postId)
            _post.value = postRepository.getPost(postId)
        }
    }
}
