package io.buszi.doughlab.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.buszi.doughlab.core.database.repository.PlanRepository
import io.buszi.doughlab.core.model.plan.SavedPlanSummary
import io.buszi.doughlab.core.model.planner.PlannerCategory
import io.buszi.doughlab.core.model.planner.PlannerDescriptor
import io.buszi.doughlab.core.model.planner.PlannerRegistry
import io.buszi.doughlab.core.model.session.FermentationSession
import io.buszi.doughlab.core.model.session.FermentationSessionTracker
import io.buszi.doughlab.core.model.text.SearchQuery
import io.buszi.doughlab.core.model.text.TextResolver
import io.buszi.doughlab.core.model.time.TimeCalculator
import io.buszi.doughlab.core.model.update.AppUpdater
import io.buszi.doughlab.feature.home.model.ActiveTimerUi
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
import org.koin.core.annotation.Provided
import kotlin.math.ceil
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

@KoinViewModel
class HomeViewModel(
    private val registry: PlannerRegistry,
    private val textResolver: TextResolver,
    planRepository: PlanRepository,
    timeCalculator: TimeCalculator,
    @Provided sessionTracker: FermentationSessionTracker,
    @Provided private val appUpdater: AppUpdater,
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val selectedCategory = MutableStateFlow<PlannerCategory?>(null)
    private val planners = MutableStateFlow<List<LocalizedPlanner>?>(null)

    val uiState: StateFlow<HomeUiState> = combine(
        query,
        selectedCategory,
        planners.filterNotNull(),
        planRepository.observePlans(),
        combine(sessionTracker.activeSession, timeCalculator.everyMinute(), ::activeTimer),
        ::createState,
    ).combine(appUpdater.availableUpdate) { state, update ->
        state.copy(appUpdate = update)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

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

    fun onUpdateClick() = appUpdater.install()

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
