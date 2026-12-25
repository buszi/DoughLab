package io.buszi.kitchenlab.feature.dough

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.buszi.kitchenlab.core.database.repository.PhotoRepository
import io.buszi.kitchenlab.core.database.repository.PlanRepository
import io.buszi.kitchenlab.core.model.photo.DishPictures
import io.buszi.kitchenlab.core.model.plan.SavedPlanSummary
import io.buszi.kitchenlab.core.model.planner.PlannerCategory
import io.buszi.kitchenlab.core.model.planner.PlannerDescriptor
import io.buszi.kitchenlab.core.model.planner.PlannerRegistry
import io.buszi.kitchenlab.core.model.session.FermentationSession
import io.buszi.kitchenlab.core.model.session.FermentationSessionTracker
import io.buszi.kitchenlab.core.model.text.SearchQuery
import io.buszi.kitchenlab.core.model.text.TextResolver
import io.buszi.kitchenlab.core.model.time.TimeCalculator
import io.buszi.kitchenlab.feature.dough.model.ActiveTimerUi
import io.buszi.kitchenlab.feature.dough.model.DoughHomeSelection
import io.buszi.kitchenlab.feature.dough.model.DoughHomeTab
import io.buszi.kitchenlab.feature.dough.model.DoughHomeUiState
import io.buszi.kitchenlab.feature.dough.model.PlannerCardUi
import io.buszi.kitchenlab.feature.dough.model.SavedPlanCardUi
import io.buszi.respawn.respawnMutableStateFlow
import kotlin.math.ceil
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.android.annotation.KoinViewModel
import org.koin.core.annotation.Provided

@KoinViewModel
class DoughHomeViewModel(
    savedStateHandle: SavedStateHandle,
    private val registry: PlannerRegistry,
    private val textResolver: TextResolver,
    private val planRepository: PlanRepository,
    photoRepository: PhotoRepository,
    timeCalculator: TimeCalculator,
    @Provided sessionTracker: FermentationSessionTracker,
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val selectedCategory = MutableStateFlow<PlannerCategory?>(null)
    private val planners = MutableStateFlow<List<LocalizedPlanner>?>(null)

    private val mutableSelection = savedStateHandle.respawnMutableStateFlow(init = { DoughHomeSelection() })

    val uiState: StateFlow<DoughHomeUiState> = combine(
        query,
        selectedCategory,
        planners.filterNotNull(),
        combine(planRepository.observePlans(), photoRepository.observeBakePictures(), ::Pair),
        combine(sessionTracker.activeSession, timeCalculator.everyMinute(), ::activeTimer),
        ::createState,
    ).combine(mutableSelection) { state, selection ->
        selection.tab?.let { state.copy(selectedTab = it) } ?: DoughHomeUiState()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DoughHomeUiState())

    init {
        viewModelScope.launch { followPlans() }
    }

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

    fun onTabSelect(tab: DoughHomeTab) {
        mutableSelection.update { it.copy(tab = tab) }
    }

    /** Picks the first tab, and later follows what was saved, started or finished on another screen. */
    private suspend fun followPlans() {
        planRepository.observePlans().collect { plans ->
            val (bakes, saved) = plans.partition { it.targetBakeAt != null }
            mutableSelection.update { it.follow(saved.map { plan -> plan.id }.toSet(), bakes.map { bake -> bake.id }.toSet()) }
        }
    }

    private suspend fun activeTimer(session: FermentationSession?, now: Instant): ActiveTimerUi? {
        val stage = session?.stageAt(now) ?: return null
        val planner = registry.planners.find { it.id == session.plannerId }
        return ActiveTimerUi(
            stage = stage.step?.let { planner?.stepTitle(it.titleKey) ?: it.titleKey },
            remainingMinutes = ceil((stage.endsAt - now) / 1.minutes).toInt(),
            temperatureCelsius = stage.step?.temperatureCelsius,
            route = planner?.planRoute(session.planId, showTimeline = true),
        )
    }

    private suspend fun createState(
        query: String,
        category: PlannerCategory?,
        planners: List<LocalizedPlanner>,
        plansWithPictures: Pair<List<SavedPlanSummary>, DishPictures>,
        activeTimer: ActiveTimerUi?,
    ): DoughHomeUiState {
        val (plans, pictures) = plansWithPictures
        val search = SearchQuery(query)
        val plannersById = planners.associateBy { it.descriptor.id }
        val (activePlans, savedPlans) = plans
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
                    route = planner?.descriptor?.planRoute(it.id, showTimeline = it.targetBakeAt != null),
                    bakeAt = it.targetBakeAt,
                    category = planner?.descriptor?.category ?: PlannerCategory.OTHER,
                    icon = planner?.descriptor?.iconRes,
                    photoPath = pictures.ofSources[it.sourcePlanId ?: it.id],
                )
            }
            .partition { it.bakeAt != null }
        return DoughHomeUiState(
            isLoading = false,
            categories = planners.map { it.descriptor.category }.distinct().sorted(),
            categoryIcons = planners.groupBy { it.descriptor.category }.mapValues { (_, inCategory) -> inCategory.first().descriptor.iconRes },
            selectedCategory = category,
            planners = planners
                .filter { category == null || it.descriptor.category == category }
                .filter { search.matches(it.title, it.subtitle, it.keywords) }
                .map {
                    PlannerCardUi(it.descriptor.id, it.title, it.subtitle, it.descriptor.iconRes, it.descriptor.route, it.descriptor.category)
                },
            activePlans = activePlans.sortedBy { it.bakeAt },
            savedPlans = savedPlans,
            activeTimer = activeTimer,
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
