package vku.recruitment.ui.saved

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import vku.recruitment.data.models.Job
import vku.recruitment.data.repository.CompanyRepository
import vku.recruitment.data.repository.JobRepository
import vku.recruitment.data.repository.MessageRepository
import vku.recruitment.ui.base.BaseViewModel

class SavedJobsViewModel(
    private val jobRepository: JobRepository,
    private val companyRepository: CompanyRepository,
    private val messageRepository: MessageRepository,
) : BaseViewModel() {

    private val _savedJobs = MutableStateFlow<List<Job>>(emptyList())
    val savedJobs: StateFlow<List<Job>> = _savedJobs.asStateFlow()

    init {
        loadSavedJobs()
    }

    fun loadSavedJobs() = launch {
        _savedJobs.value = jobRepository.getSavedJobs()
    }

    fun clearAll(onDone: () -> Unit) = launch {
        jobRepository.clearSavedJobs()
        _savedJobs.value = emptyList()
        onDone()
    }

    fun remove(jobId: Long) = launch {
        jobRepository.setSaved(jobId, saved = false)
        _savedJobs.update { jobs -> jobs.filterNot { it.id == jobId } }
    }

    /** Opens the chat with the company that posted [job]. */
    fun messageCompany(job: Job, onChatReady: (Long) -> Unit) = launch {
        val company = companyRepository.getCompany(job.companyId)
        val conversation = messageRepository.startConversation(company.userId)
        onChatReady(conversation.id)
    }
}
