package io.buszi.doughlab.core.planner.plan

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.buszi.doughlab.core.ai.assistant.CulinaryAssistant
import io.buszi.doughlab.core.database.repository.PlanRepository
import io.buszi.doughlab.core.math.dough.DoughConfig
import io.buszi.doughlab.core.math.dough.DoughPlanner
import io.buszi.doughlab.core.model.ingredient.IngredientItem
import io.buszi.doughlab.core.model.ingredient.IngredientRole
import io.buszi.doughlab.core.model.plan.SavedPlan
import io.buszi.doughlab.core.model.planner.PlannerRegistry
import io.buszi.doughlab.core.model.session.FermentationSession
import io.buszi.doughlab.core.model.session.FermentationSessionTracker
import io.buszi.doughlab.core.model.session.SessionStep
import io.buszi.doughlab.core.model.time.TimeCalculator
import io.buszi.doughlab.core.planner.plan.model.BakeDraft
import io.buszi.doughlab.core.planner.plan.model.BakeScheduleUi
import io.buszi.doughlab.core.planner.plan.model.PlanDetailUiState
import io.buszi.doughlab.core.planner.plan.model.PlanTimer
import io.buszi.doughlab.core.planner.plan.model.TimelineStepUi
import io.buszi.doughlab.core.ui.component.PrepTimelineStatus
import io.buszi.respawn.respawnMutableStateFlow
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.koin.android.annotation.KoinViewModel
import org.koin.core.annotation.InjectedParam
import org.koin.core.annotation.Provided

@KoinViewModel
class PlanDetailViewModel(
    @InjectedParam private val planId: String,
    savedStateHandle: SavedStateHandle,
    private val planRepository: PlanRepository,
    private val plannerRegistry: PlannerRegistry,
    private val timeCalculator: TimeCalculator,
    @Provided private val sessionTracker: FermentationSessionTracker,
    @Provided assistant: CulinaryAssistant,
) : ViewModel() {

    val canAskAssistant: Boolean = assistant.isSupported

    private val mutableBakeDraft = savedStateHandle.respawnMutableStateFlow(init = { BakeDraft() })

    private val startedBakes = Channel<String>(Channel.BUFFERED)

    /** The id of each bake started here, to open it. */
    val startedBakeIds: Flow<String> = startedBakes.receiveAsFlow()

    private var isDeleting = false

    val uiState: StateFlow<PlanDetailUiState> = combine(
        planRepository.observePlan(planId),
        sessionTracker.activeSession,
        timeCalculator.everyMinute(),
        mutableBakeDraft,
        ::createState,
    ).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PlanDetailUiState.Loading)

    fun onEvent(event: PlanDetailEvent) {
        viewModelScope.launch {
            when (event) {
                is PlanDetailEvent.CheckIngredient -> planRepository.setIngredientChecked(event.id, event.checked)
                is PlanDetailEvent.AddTopping -> planRepository.addIngredient(planId, topping(event))
                is PlanDetailEvent.RemoveTopping -> planRepository.deleteIngredient(event.id)
                PlanDetailEvent.ScheduleBake -> suggestBakeTime()
                is PlanDetailEvent.MoveBakeDay -> moveBake { timeCalculator.plusDays(it, event.days) }
                is PlanDetailEvent.MoveBakeTime -> moveBake { it + event.minutes.minutes }
                PlanDetailEvent.DismissSchedule -> mutableBakeDraft.value = BakeDraft()
                PlanDetailEvent.StartBaking -> startBaking()
                PlanDetailEvent.StartTimer -> startTimer()
                PlanDetailEvent.StopTimer -> sessionTracker.stop()
                PlanDetailEvent.DeletePlan -> {
                    isDeleting = true
                    stopOwnTimer()
                    planRepository.deletePlan(planId)
                }
            }
        }
    }

    private suspend fun suggestBakeTime() {
        val config = planRepository.observePlan(planId).first()?.readConfig() ?: return
        mutableBakeDraft.value = BakeDraft(config.suggestedBakeAt(timeCalculator))
    }

    private fun moveBake(change: (Instant) -> Instant) {
        mutableBakeDraft.value = BakeDraft(mutableBakeDraft.value.bakeAt?.let(change))
    }

    private suspend fun startBaking() {
        val bakeAt = mutableBakeDraft.value.bakeAt ?: return
        if (bakeAt <= timeCalculator.now()) return
        // Cleared first, so that a double tap doesn't start two bakes.
        mutableBakeDraft.value = BakeDraft()
        planRepository.startBake(planId, bakeAt)?.let { startedBakes.send(it) }
    }

    private fun stopOwnTimer() {
        if (sessionTracker.activeSession.value?.planId == planId) sessionTracker.stop()
    }

    /** The repository gives the topping its id. */
    private fun topping(event: PlanDetailEvent.AddTopping) =
        IngredientItem(id = "", nameKey = event.name.trim(), amountGrams = event.grams, role = IngredientRole.TOPPING)

    private suspend fun startTimer() {
        val plan = planRepository.observePlan(planId).first() ?: return
        val bakeAt = plan.targetBakeAt ?: return
        val timeline = plan.readConfig()?.timeline(bakeAt) ?: return
        sessionTracker.start(
            FermentationSession(
                planId = plan.id,
                plannerId = plan.plannerId,
                planTitle = plan.title,
                steps = timeline.steps.map { SessionStep(it.titleKey, timeline.startOf(it), it.temperatureCelsius) },
            ),
        )
    }

    private suspend fun createState(
        plan: SavedPlan?,
        session: FermentationSession?,
        now: Instant,
        draft: BakeDraft,
    ): PlanDetailUiState {
        if (plan == null) return if (isDeleting) PlanDetailUiState.Deleted else PlanDetailUiState.NotFound
        val planner = plan.planner()
        val config = plan.readConfig()
        val (dough, toppings) = plan.ingredients.partition { it.role in DOUGH_ROLES }
        val steps = config?.steps(plan.targetBakeAt, now).orEmpty()
        return PlanDetailUiState.Ready(
            title = plan.title,
            config = config,
            names = planner?.names(plan, steps).orEmpty(),
            dough = dough,
            toppings = toppings,
            steps = steps,
            timer = when {
                steps.isEmpty() || plan.targetBakeAt.let { it == null || it <= now } -> PlanTimer.UNAVAILABLE
                session?.planId == plan.id -> PlanTimer.RUNNING
                else -> PlanTimer.READY
            },
            isBaking = plan.targetBakeAt != null,
            newBake = draft.bakeAt?.let { config?.schedule(bakeAt = it, now) },
        )
    }

    private fun SavedPlan.planner() = plannerRegistry.planners.find { it.id == plannerId } as? DoughPlanner

    private fun SavedPlan.readConfig(): DoughConfig? = planner()?.readConfig(configJson)

    private suspend fun DoughPlanner.names(plan: SavedPlan, steps: List<TimelineStepUi>): Map<String, String> = buildMap {
        for (step in steps) put(step.titleKey, stepTitle(step.titleKey))
        for (item in plan.ingredients) {
            val name = ingredientName(item.nameKey)
            if (name != item.nameKey) put(item.nameKey, name)
        }
    }

    private fun DoughConfig.schedule(bakeAt: Instant, now: Instant): BakeScheduleUi {
        val startAt = timeline(bakeAt).startAt
        return BakeScheduleUi(startAt, bakeAt, isStartInPast = startAt < now, isBakeInPast = bakeAt <= now)
    }

    /** @param bakeAt null leaves the steps without dates. */
    private fun DoughConfig.steps(bakeAt: Instant?, now: Instant): List<TimelineStepUi> {
        // Without a schedule only the order and lengths matter, and those are the same at any time.
        val timeline = timeline(bakeAt ?: now)
        return timeline.steps.map { step ->
            val startAt = timeline.startOf(step)
            val endAt = startAt + (step.durationMinutes ?: 0).minutes
            TimelineStepUi(
                titleKey = step.titleKey,
                offsetMinutes = step.offsetMinutesFromStart,
                startAt = startAt.takeIf { bakeAt != null },
                durationMinutes = step.durationMinutes,
                temperatureCelsius = step.temperatureCelsius,
                status = when {
                    bakeAt == null || now < startAt -> PrepTimelineStatus.UPCOMING
                    now < endAt -> PrepTimelineStatus.ACTIVE
                    else -> PrepTimelineStatus.COMPLETED
                },
            )
        }
    }

    private companion object {
        val DOUGH_ROLES = setOf(
            IngredientRole.FLOUR,
            IngredientRole.WATER,
            IngredientRole.YEAST,
            IngredientRole.SALT,
            IngredientRole.FAT,
            IngredientRole.PREFERMENT,
        )
    }
}
