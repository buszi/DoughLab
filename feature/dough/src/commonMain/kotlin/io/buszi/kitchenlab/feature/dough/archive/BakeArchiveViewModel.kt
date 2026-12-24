package io.buszi.kitchenlab.feature.dough.archive

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation3.runtime.NavKey
import io.buszi.kitchenlab.core.database.repository.PhotoRepository
import io.buszi.kitchenlab.core.database.repository.PlanRepository
import io.buszi.kitchenlab.core.model.plan.SavedPlanSummary
import io.buszi.kitchenlab.core.model.planner.PlannerDescriptor
import io.buszi.kitchenlab.core.model.planner.PlannerRegistry
import io.buszi.kitchenlab.core.model.text.SearchQuery
import io.buszi.kitchenlab.core.model.text.TextResolver
import io.buszi.kitchenlab.core.ui.archive.model.ArchiveItemUi
import io.buszi.kitchenlab.core.ui.archive.model.ArchiveUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.stateIn
import org.koin.android.annotation.KoinViewModel

/** Finished bakes of every planner, known only through the registry. */
@KoinViewModel
internal class BakeArchiveViewModel(
    private val registry: PlannerRegistry,
    private val textResolver: TextResolver,
    planRepository: PlanRepository,
    photoRepository: PhotoRepository,
) : ViewModel() {

    private val query = MutableStateFlow("")

    /** The summaries depend on it. Null until the screen says what it is. */
    private val language = MutableStateFlow<String?>(null)

    private val bakes = planRepository.observeFinishedBakes().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val items = combine(bakes.filterNotNull(), photoRepository.observeBakePictures(), language.filterNotNull()) { bakes, pictures, _ ->
        bakes.mapNotNull { it.toItem(pictures.ofItems[it.id]) }
    }

    val uiState: StateFlow<ArchiveUiState> = combine(items, query) { items, text ->
        val search = SearchQuery(text)
        ArchiveUiState(isLoading = false, items.filter { search.matches(it.title, it.result.note) }, isFiltered = !search.isEmpty)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ArchiveUiState())

    fun onLanguageChange(tag: String) {
        language.value = tag
    }

    fun onQueryChange(text: String) {
        query.value = text
    }

    /** Null if nothing in this version of the app can show the bake. */
    fun routeOf(bakeId: String): NavKey? = plannerOf(bakeId)?.planRoute(bakeId)

    /** Null like [routeOf]. */
    fun plannerOf(bakeId: String): PlannerDescriptor? = bakes.value?.find { it.id == bakeId }?.planner()

    private fun SavedPlanSummary.planner() = registry.planners.find { it.id == plannerId }

    private suspend fun SavedPlanSummary.toItem(photoPath: String?): ArchiveItemUi? {
        val planner = planner()
        return ArchiveItemUi(
            id = id,
            title = title,
            summary = planner?.run { describePlan(configJson) ?: textResolver.resolve(titleRes) }.orEmpty(),
            cookedAt = bakedAt ?: return null,
            result = result,
            photoPath = photoPath,
            canOpen = planner != null,
        )
    }
}
