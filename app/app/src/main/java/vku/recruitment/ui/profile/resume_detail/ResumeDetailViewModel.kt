package vku.recruitment.ui.profile.resume_detail

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import vku.recruitment.data.local.CachedFile
import vku.recruitment.data.models.Resume
import vku.recruitment.data.repository.ResumeRepository
import vku.recruitment.ui.base.BaseViewModel

class ResumeDetailViewModel(
    private val resumeRepository: ResumeRepository,
) : BaseViewModel() {

    private val _resume = MutableStateFlow<Resume?>(null)
    val resume: StateFlow<Resume?> = _resume.asStateFlow()

    private val _saved = MutableStateFlow(false)
    /** True after the corrected analysis was saved. */
    val saved: StateFlow<Boolean> = _saved.asStateFlow()

    fun load(id: Long) = launch {
        _resume.value = resumeRepository.getResume(id)
    }

    /** Saves the candidate's corrections; [skillsText] is comma-separated. */
    fun saveAnalysis(id: Long, skillsText: String, yearsText: String) {
        _saved.value = false
        launch {
            val skills = skillsText.split(',').map { it.trim() }.filter { it.isNotBlank() }
            _resume.value = resumeRepository.updateAnalysis(id, skills, yearsText.toDoubleOrNull())
            _saved.value = true
        }
    }

    fun delete(id: Long, onDeleted: () -> Unit) = launch {
        resumeRepository.delete(id)
        onDeleted()
    }

    /** Downloads the file, then hands it to [open] to show in another app. */
    fun openFile(resume: Resume, open: (CachedFile) -> Unit) = launch {
        open(resumeRepository.downloadToCache(resume.id, resume.filename))
    }
}
