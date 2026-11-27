package vku.recruitment.ui.profile.resumes

import android.net.Uri
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import vku.recruitment.data.models.Resume
import vku.recruitment.data.repository.ResumeRepository
import vku.recruitment.data.repository.UserRepository
import vku.recruitment.ui.base.BaseViewModel

data class ResumesUiState(
    /** Null until the first load. */
    val resumes: List<Resume>? = null,
    val selectedResumeId: Long? = null,
) {
    /** The server is still analysing at least one CV, so the list should refresh. */
    val hasPending: Boolean get() = resumes.orEmpty().any { it.status in PENDING_STATUSES }

    private companion object {
        val PENDING_STATUSES = setOf("pending", "processing")
    }
}

class ResumesViewModel(
    private val resumeRepository: ResumeRepository,
    private val userRepository: UserRepository,
) : BaseViewModel() {

    private val _uiState = MutableStateFlow(ResumesUiState())
    val uiState: StateFlow<ResumesUiState> = _uiState.asStateFlow()

    init {
        launch(showLoading = false) {
            val selected = userRepository.getCurrentUser().selectedResumeId
            _uiState.update { it.copy(selectedResumeId = selected) }
        }
    }

    /** [quiet] refreshes in the background without the loading indicator. */
    fun loadResumes(quiet: Boolean = false) = launch(showLoading = !quiet) {
        val resumes = resumeRepository.getResumes()
        _uiState.update { it.copy(resumes = resumes) }
    }

    fun upload(uri: Uri) = launch {
        resumeRepository.upload(uri)
        _uiState.update { it.copy(resumes = resumeRepository.getResumes()) }
    }

    fun select(id: Long) = launch {
        resumeRepository.select(id)
        _uiState.update { it.copy(selectedResumeId = id) }
    }
}
