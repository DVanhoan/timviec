package vku.recruitment.ui.community.new_post

import android.net.Uri
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import vku.recruitment.data.models.Job
import vku.recruitment.data.models.User
import vku.recruitment.data.repository.JobRepository
import vku.recruitment.data.repository.PostRepository
import vku.recruitment.data.repository.UserRepository
import vku.recruitment.ui.base.BaseViewModel

class NewPostViewModel(
    private val postRepository: PostRepository,
    private val jobRepository: JobRepository,
    private val userRepository: UserRepository,
) : BaseViewModel() {

    private val _author = MutableStateFlow<User?>(null)
    val author: StateFlow<User?> = _author.asStateFlow()

    /** The job being shared, when the post was started from a job. */
    private val _job = MutableStateFlow<Job?>(null)
    val job: StateFlow<Job?> = _job.asStateFlow()

    fun load(jobId: Long) = launch {
        _author.value = userRepository.getCurrentUser()
        if (jobId > 0) _job.value = jobRepository.getJob(jobId)
    }

    fun submit(title: String, body: String, jobId: Long, image: Uri?, onPosted: (Long) -> Unit) = launch {
        onPosted(postRepository.create(title, body, jobId, image))
    }
}
