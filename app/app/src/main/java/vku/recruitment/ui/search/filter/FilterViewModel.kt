package vku.recruitment.ui.search.filter

import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.lifecycle.ViewModel

/** Edits a copy of the shared filters; nothing changes for Search until [applyFilters]. */
class FilterViewModel(
    private val sharedFilters: SnapshotStateMap<String, String>,
) : ViewModel() {

    val localFilters: SnapshotStateMap<String, String> = mutableStateMapOf<String, String>().apply {
        putAll(sharedFilters)
    }

    fun applyFilters(onApplied: () -> Unit) {
        sharedFilters.clear()
        sharedFilters.putAll(localFilters.filterValues { it.isNotBlank() })
        onApplied()
    }

    fun resetFilters() {
        localFilters.clear()
    }
}
