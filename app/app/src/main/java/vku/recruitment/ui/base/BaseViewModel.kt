package vku.recruitment.ui.base

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import vku.recruitment.utils.UiText
import vku.recruitment.utils.toUiText

/**
 * Shared loading and error handling for every screen.
 *
 * Call [launch] instead of `viewModelScope.launch`: it shows [loading] while the block runs,
 * turns any failure into [error] and logs it under the ViewModel's class name, so a failed
 * request can be found in Logcat by filtering on that tag.
 */
abstract class BaseViewModel : ViewModel() {

    private val tag: String = javaClass.simpleName

    private val runningTasks = MutableStateFlow(0)

    /** True while at least one [launch] block with `showLoading = true` is running. */
    val loading: StateFlow<Boolean> = runningTasks
        .map { it > 0 }
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    private val _error = MutableStateFlow<UiText?>(null)
    val error: StateFlow<UiText?> = _error.asStateFlow()

    fun clearError() {
        _error.value = null
    }

    protected fun showError(text: UiText) {
        _error.value = text
    }

    /**
     * @param showLoading count this block in [loading].
     * @param reportErrors show a failure in [error]; false for optional data that may just be hidden.
     */
    protected fun launch(
        showLoading: Boolean = true,
        reportErrors: Boolean = true,
        onError: (Throwable) -> Unit = {},
        block: suspend CoroutineScope.() -> Unit,
    ): Job = viewModelScope.launch {
        if (showLoading) runningTasks.update { it + 1 }
        if (reportErrors) _error.value = null
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(tag, "Request failed", e)
            if (reportErrors) _error.value = e.toUiText()
            onError(e)
        } finally {
            if (showLoading) runningTasks.update { it - 1 }
        }
    }
}
