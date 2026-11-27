package vku.recruitment.ui.search.categories

import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.lifecycle.ViewModel
import vku.recruitment.utils.FilterKeys

/** Picking a category starts a new search filtered by it. */
class CategoriesViewModel(
    private val sharedFilters: SnapshotStateMap<String, String>,
) : ViewModel() {

    fun select(category: String) {
        sharedFilters.clear()
        sharedFilters[FilterKeys.CATEGORY] = category
    }
}
