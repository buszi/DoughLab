package io.buszi.kitchenlab.feature.home

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.buszi.kitchenlab.core.database.repository.PlanRepository
import io.buszi.kitchenlab.core.model.plan.SavedPlanSummary
import io.buszi.kitchenlab.core.model.planner.PlannerCategory
import io.buszi.kitchenlab.core.model.planner.PlannerDescriptor
import io.buszi.kitchenlab.core.model.planner.PlannerRegistry
import io.buszi.kitchenlab.core.model.session.FermentationSession
import io.buszi.kitchenlab.core.model.session.FermentationSessionTracker
import io.buszi.kitchenlab.core.model.text.SearchQuery
import io.buszi.kitchenlab.core.model.text.TextResolver
import io.buszi.kitchenlab.core.model.time.TimeCalculator
import io.buszi.kitchenlab.core.model.update.AppUpdater
import io.buszi.kitchenlab.feature.home.model.ActiveTimerUi
import io.buszi.kitchenlab.feature.home.model.HomeSelection
import io.buszi.kitchenlab.feature.home.model.HomeTab
import io.buszi.kitchenlab.feature.home.model.HomeUiState
import io.buszi.kitchenlab.feature.home.model.PlannerCardUi
import io.buszi.kitchenlab.feature.home.model.SavedPlanCardUi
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
import kotlinx.coroutines.launch
import org.koin.android.annotation.KoinViewModel
import org.koin.core.annotation.Provided

@KoinViewModel
class HomeViewModel(
    savedStateHandle: SavedStateHandle,
    private val registry: PlannerRegistry,
    private val textResolver: TextResolver,
    private val planRepository: PlanRepository,
    timeCalculator: TimeCalculator,
    @Provided sessionTracker: FermentationSessionTracker,
    @Provided private val appUpdater: AppUpdater,
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val selectedCategory = MutableStateFlow<PlannerCategory?>(null)
    private val planners = MutableStateFlow<List<LocalizedPlanner>?>(null)

    private val mutableSelection = savedStateHandle.respawnMutableStateFlow(init = { HomeSelection() })

    val uiState: StateFlow<HomeUiState> = combine(
        query,
        selectedCategory,
        planners.filterNotNull(),
        planRepository.observePlans(),
        combine(sessionTracker.activeSession, timeCalculator.everyMinute(), ::activeTimer),
        ::createState,
    ).combine(appUpdater.availableUpdate) { state, update ->
        state.copy(appUpdate = update)
    }.combine(mutableSelection) { state, selection ->
        selection.tab?.let { state.copy(selectedTab = it) } ?: HomeUiState()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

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

    fun onTabSelect(tab: HomeTab) {
        mutableSelection.value = HomeSelection(tab)
    }

    fun onUpdateClick() = appUpdater.install()

    /** Picks the first tab, and later shows the tab of a plan just saved, or a bake just started, on another screen. */
    private suspend fun followPlans() {
        var known: List<SavedPlanSummary>? = null
        planRepository.observePlans().collect { plans ->
            val knownIds = known?.map { it.id }?.toSet()
            val added = if (knownIds == null) emptyList() else plans.filter { it.id !in knownIds }
            val isBaking = plans.any { it.targetBakeAt != null }
            val wasBaking = known?.any { it.targetBakeAt != null } == true
            val tab = mutableSelection.value.tab
            known = plans
            when {
                tab == null -> onTabSelect(if (isBaking) HomeTab.BAKING else if (plans.isNotEmpty()) HomeTab.PLANS else HomeTab.CREATE)
                added.any { it.targetBakeAt != null } -> onTabSelect(HomeTab.BAKING)
                added.isNotEmpty() -> onTabSelect(HomeTab.PLANS)
                tab == HomeTab.BAKING && wasBaking && !isBaking -> onTabSelect(HomeTab.PLANS)
            }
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
        plans: List<SavedPlanSummary>,
        activeTimer: ActiveTimerUi?,
    ): HomeUiState {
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
                )
            }
            .partition { it.bakeAt != null }
        return HomeUiState(
            isLoading = false,
            categories = planners.map { it.descriptor.category }.distinct().sorted(),
            selectedCategory = category,
            planners = planners
                .filter { category == null || it.descriptor.category == category }
                .filter { search.matches(it.title, it.subtitle, it.keywords) }
                .map { PlannerCardUi(it.descriptor.id, it.title, it.subtitle, it.descriptor.iconRes, it.descriptor.route) },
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
