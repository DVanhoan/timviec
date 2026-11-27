package vku.recruitment.ui.interview

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import vku.recruitment.data.models.Interview
import vku.recruitment.data.repository.InterviewRepository

/**
 * Activity-scoped so every interview screen shares the same current session.
 *
 * The calls are suspend functions on purpose: the prepare, room and grading screens drive
 * their own step-by-step UI (progress, retry) around each call and catch failures themselves.
 */
class InterviewViewModel(private val repository: InterviewRepository) : ViewModel() {

    var current by mutableStateOf<Interview?>(null)
        private set

    /** Null until loaded. */
    var history by mutableStateOf<List<Interview>?>(null)
        private set

    suspend fun create() {
        current = repository.create(
            InterviewDraft.role, InterviewDraft.level, InterviewDraft.language, InterviewDraft.mode,
            InterviewDraft.count, InterviewDraft.jobId,
        )
    }

    suspend fun answer(position: Int, text: String) {
        val session = current ?: return
        current = repository.answer(session.id, position, text)
    }

    suspend fun finish() {
        val session = current ?: return
        current = repository.finish(session.id)
    }

    suspend fun open(id: Long) {
        current = repository.get(id)
    }

    suspend fun loadHistory() {
        history = repository.list()
    }

    suspend fun delete(id: Long) {
        repository.delete(id)
        history = history?.filterNot { it.id == id }
    }
}
