package io.buszi.doughlab.feature.pizza.plan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.buszi.doughlab.core.database.repository.PlanRepository
import io.buszi.doughlab.core.model.ingredient.IngredientItem
import io.buszi.doughlab.core.model.ingredient.IngredientRole
import io.buszi.doughlab.core.model.plan.SavedPlan
import io.buszi.doughlab.core.model.time.TimeCalculator
import io.buszi.doughlab.core.ui.component.PrepTimelineStatus
import io.buszi.doughlab.feature.pizza.calculator.model.PizzaConfig
import io.buszi.doughlab.feature.pizza.plan.model.PlanDetailUiState
import io.buszi.doughlab.feature.pizza.plan.model.TimelineStepUi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.koin.android.annotation.KoinViewModel
import org.koin.core.annotation.InjectedParam
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

@KoinViewModel
class PlanDetailViewModel(
    @InjectedParam private val planId: String,
    private val planRepository: PlanRepository,
    private val timeCalculator: TimeCalculator,
) : ViewModel() {

    private var isDeleting = false

    val uiState: StateFlow<PlanDetailUiState> = combine(planRepository.observePlan(planId), currentTime(), ::createState)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PlanDetailUiState.Loading)

    fun onEvent(event: PlanDetailEvent) {
        viewModelScope.launch {
            when (event) {
                is PlanDetailEvent.CheckIngredient -> planRepository.setIngredientChecked(event.id, event.checked)
                is PlanDetailEvent.AddTopping -> planRepository.addIngredient(planId, topping(event))
                is PlanDetailEvent.RemoveTopping -> planRepository.deleteIngredient(event.id)
                PlanDetailEvent.DeletePlan -> {
                    isDeleting = true
                    planRepository.deletePlan(planId)
                }
            }
        }
    }

    /** The repository gives the topping its id. */
    private fun topping(event: PlanDetailEvent.AddTopping) =
        IngredientItem(id = "", nameKey = event.name.trim(), amountGrams = event.grams, role = IngredientRole.TOPPING)

    /** Keeps the current step up to date while the screen is open. */
    private fun currentTime(): Flow<Instant> = flow {
        while (true) {
            emit(timeCalculator.now())
            delay(1.minutes)
        }
    }

    private fun createState(plan: SavedPlan?, now: Instant): PlanDetailUiState {
        if (plan == null) return if (isDeleting) PlanDetailUiState.Deleted else PlanDetailUiState.NotFound
        val config = PizzaConfig.fromJson(plan.configJson)
        val (dough, toppings) = plan.ingredients.partition { it.role in DOUGH_ROLES }
        return PlanDetailUiState.Ready(
            title = plan.title,
            config = config,
            dough = dough,
            toppings = toppings,
            steps = plan.targetBakeAt?.let { config?.steps(bakeAt = it, now) }.orEmpty(),
        )
    }

    private fun PizzaConfig.steps(bakeAt: Instant, now: Instant): List<TimelineStepUi> {
        val timeline = timeline(bakeAt)
        return timeline.steps.map { step ->
            val startAt = timeline.startOf(step)
            val endAt = startAt + (step.durationMinutes ?: 0).minutes
            TimelineStepUi(
                titleKey = step.titleKey,
                startAt = startAt,
                durationMinutes = step.durationMinutes,
                temperatureCelsius = step.temperatureCelsius,
                status = when {
                    now < startAt -> PrepTimelineStatus.UPCOMING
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
