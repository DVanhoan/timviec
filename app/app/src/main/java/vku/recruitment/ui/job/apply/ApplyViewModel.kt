package vku.recruitment.ui.job.apply

import android.net.Uri
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import vku.recruitment.data.models.Job
import vku.recruitment.data.models.Resume
import vku.recruitment.data.repository.InterviewRepository
import vku.recruitment.data.repository.JobRepository
import vku.recruitment.data.repository.ResumeRepository
import vku.recruitment.data.repository.UserRepository
import vku.recruitment.ui.base.BaseViewModel
import vku.recruitment.data.models.Interview

data class ApplyUiState(
    val job: Job? = null,
    val resumes: List<Resume> = emptyList(),
    val selectedResumeId: Long = 0,
    /** Graded practice interviews the candidate may attach (RS-08), ones for this job first. */
    val interviews: List<Interview> = emptyList(),
    val attachedInterviewId: Long? = null,
)

class ApplyViewModel(
    private val jobRepository: JobRepository,
    private val resumeRepository: ResumeRepository,
    private val userRepository: UserRepository,
    private val interviewRepository: InterviewRepository,
) : BaseViewModel() {

    private val _uiState = MutableStateFlow(ApplyUiState())
    val uiState: StateFlow<ApplyUiState> = _uiState.asStateFlow()

    fun loadData(jobId: Long) {
        loadInterviews(jobId)
        launch {
            val user = userRepository.getCurrentUser()
            _uiState.update {
                it.copy(
                    selectedResumeId = user.selectedResumeId ?: 0,
                    job = jobRepository.getJob(jobId),
                    resumes = resumeRepository.getResumes(),
                )
            }
        }
    }

    /** Optional section: if the list cannot load it is simply hidden, without an error. */
    private fun loadInterviews(jobId: Long) = launch(showLoading = false, reportErrors = false) {
        val graded = interviewRepository.list()
            .filter { it.status == Interview.STATUS_EVALUATED }
            .sortedByDescending { it.jobId == jobId }
        _uiState.update { it.copy(interviews = graded) }
    }

    fun selectResume(resumeId: Long) = _uiState.update { it.copy(selectedResumeId = resumeId) }

    fun toggleInterview(id: Long) = _uiState.update {
        it.copy(attachedInterviewId = if (it.attachedInterviewId == id) null else id)
    }

    fun uploadResume(uri: Uri, onUploaded: () -> Unit) = launch {
        resumeRepository.upload(uri)
        _uiState.update { it.copy(resumes = resumeRepository.getResumes()) }
        onUploaded()
    }

    fun apply(jobId: Long, coverLetter: String, onSuccess: () -> Unit) = launch {
        val state = _uiState.value
        jobRepository.apply(jobId, state.selectedResumeId, coverLetter, state.attachedInterviewId)
        onSuccess()
    }
}
