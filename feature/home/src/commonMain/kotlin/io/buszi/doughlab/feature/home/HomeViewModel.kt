package io.buszi.doughlab.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.buszi.doughlab.core.database.repository.PlanRepository
import io.buszi.doughlab.core.model.plan.SavedPlanSummary
import io.buszi.doughlab.core.model.planner.PlannerCategory
import io.buszi.doughlab.core.model.planner.PlannerDescriptor
import io.buszi.doughlab.core.model.planner.PlannerRegistry
import io.buszi.doughlab.feature.home.model.HomeUiState
import io.buszi.doughlab.feature.home.model.PlannerCardUi
import io.buszi.doughlab.feature.home.model.SavedPlanCardUi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.koin.android.annotation.KoinViewModel

@KoinViewModel
class HomeViewModel(
    private val registry: PlannerRegistry,
    private val textResolver: TextResolver,
    planRepository: PlanRepository,
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val selectedCategory = MutableStateFlow<PlannerCategory?>(null)
    private val planners = MutableStateFlow<List<LocalizedPlanner>?>(null)

    val uiState: StateFlow<HomeUiState> = combine(
        query,
        selectedCategory,
        planners.filterNotNull(),
        planRepository.observePlans(),
        ::createState,
    ).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    /** Call on start and whenever the app's language changes. */
    fun loadTexts() {
        viewModelScope.launch {
            planners.value = registry.planners.map { planner ->
                LocalizedPlanner(
                    descriptor = planner,
                    title = textResolver.resolve(planner.titleRes),
                    subtitle = textResolver.resolve(planner.subtitleRes),
                    keywords = (planner.searchTagsRes + planner.category.labelRes)
                        .map { textResolver.resolve(it) }
                        .joinToString(" "),
                )
            }
        }
    }

    fun onQueryChange(text: String) {
        query.value = text
    }

    fun onCategorySelect(category: PlannerCategory?) {
        selectedCategory.value = category
    }

    private suspend fun createState(
        query: String,
        category: PlannerCategory?,
        planners: List<LocalizedPlanner>,
        plans: List<SavedPlanSummary>,
    ): HomeUiState {
        val search = SearchQuery(query)
        val plannersById = planners.associateBy { it.descriptor.id }
        return HomeUiState(
            isLoading = false,
            categories = planners.map { it.descriptor.category }.distinct().sorted(),
            selectedCategory = category,
            planners = planners
                .filter { category == null || it.descriptor.category == category }
                .filter { search.matches(it.title, it.subtitle, it.keywords) }
                .map { PlannerCardUi(it.descriptor.id, it.title, it.subtitle, it.descriptor.iconRes, it.descriptor.route) },
            savedPlans = plans
                .filter { category == null || plannersById[it.plannerId]?.descriptor?.category == category }
                .filter { search.matches(it.title, plannersById[it.plannerId]?.title.orEmpty()) }
                .map {
                    val planner = plannersById[it.plannerId]
                    SavedPlanCardUi(
                        id = it.id,
                        title = it.title,
                        summary = planner?.descriptor?.describePlan(it.configJson) ?: planner?.title.orEmpty(),
                        checkedCount = it.checkedCount,
                        ingredientCount = it.ingredientCount,
                        route = planner?.descriptor?.planRoute(it.id),
                    )
                },
            isFiltered = category != null || !search.isEmpty,
        )
    }

    private class LocalizedPlanner(
        val descriptor: PlannerDescriptor,
        val title: String,
        val subtitle: String,
        val keywords: String,
    )
}
