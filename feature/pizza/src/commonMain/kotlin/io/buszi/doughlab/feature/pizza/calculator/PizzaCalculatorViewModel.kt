package io.buszi.doughlab.feature.pizza.calculator

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.buszi.doughlab.core.database.repository.PlanRepository
import io.buszi.doughlab.core.model.plan.PlanDraft
import io.buszi.doughlab.core.model.time.TimeCalculator
import io.buszi.doughlab.core.pizza.dough.Biga
import io.buszi.doughlab.core.pizza.dough.PrefermentMode
import io.buszi.doughlab.core.pizza.napoletana.NapoletanaInput
import io.buszi.doughlab.feature.pizza.calculator.model.PizzaCalculatorUiState
import io.buszi.doughlab.feature.pizza.calculator.model.PizzaConfig
import io.buszi.doughlab.feature.pizza.calculator.model.PizzaStyle
import io.buszi.doughlab.feature.pizza.planner.TegliaPlannerDescriptor
import io.buszi.respawn.respawnMutableStateFlow
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalTime
import org.koin.android.annotation.KoinViewModel
import org.koin.core.annotation.InjectedParam
import kotlin.time.Duration.Companion.minutes

@KoinViewModel
class PizzaCalculatorViewModel(
    @InjectedParam plannerId: String,
    savedStateHandle: SavedStateHandle,
    private val planRepository: PlanRepository,
    private val timeCalculator: TimeCalculator,
) : ViewModel() {

    private val mutableConfig = savedStateHandle.respawnMutableStateFlow(init = { PizzaConfig(startingStyle(plannerId)) })

    private val mutableUiState = MutableStateFlow(createState(mutableConfig.value))
    val uiState: StateFlow<PizzaCalculatorUiState> = mutableUiState.asStateFlow()

    private val savedPlans = Channel<String>(Channel.BUFFERED)

    /** Ids of plans as they are saved, each delivered once. */
    val savedPlanIds: Flow<String> = savedPlans.receiveAsFlow()

    private var isSaving = false

    fun onEvent(event: PizzaCalculatorEvent) {
        val state = mutableUiState.value
        val config = state.config
        val changed = when (event) {
            is PizzaCalculatorEvent.SelectStyle -> config.copy(style = event.style)
            is PizzaCalculatorEvent.SelectPreferment -> config.copy(napoletana = config.napoletana.withPreferment(event.mode))
            is PizzaCalculatorEvent.UpdateNapoletana -> config.copy(napoletana = event.change(config.napoletana))
            is PizzaCalculatorEvent.UpdateTeglia -> config.copy(teglia = event.change(config.teglia))
            is PizzaCalculatorEvent.UpdateFermentation -> config.withFermentation(event.change(config.fermentation))
            PizzaCalculatorEvent.IncreaseYeast -> config.withYeastPercent(state.yeastPercent.step(yeastStep(state.yeastPercent), YEAST_PERCENT))
            PizzaCalculatorEvent.DecreaseYeast -> config.withYeastPercent(state.yeastPercent.step(-yeastStep(state.yeastPercent), YEAST_PERCENT))
            PizzaCalculatorEvent.ResetYeast -> config.withYeastPercent(null)
            is PizzaCalculatorEvent.MoveBakeDay -> config.copy(bakeAt = timeCalculator.plusDays(state.bakeAt, event.days))
            is PizzaCalculatorEvent.MoveBakeTime -> config.copy(bakeAt = state.bakeAt + event.minutes.minutes)
        }
        mutableConfig.value = changed
        mutableUiState.value = createState(changed)
    }

    fun savePlan(title: String) {
        if (isSaving) return
        isSaving = true
        // Fixes the suggested bake time, which would otherwise move on.
        val state = mutableUiState.value
        val config = state.config.copy(bakeAt = state.bakeAt)
        val draft = PlanDraft(config.plannerId, title.trim(), state.bakeAt, config.toJson(), config.ingredients())
        viewModelScope.launch {
            try {
                savedPlans.send(planRepository.createPlan(draft))
            } finally {
                isSaving = false
            }
        }
    }

    private fun createState(config: PizzaConfig): PizzaCalculatorUiState {
        val now = timeCalculator.now()
        val preparation = now - config.timeline(bakeAt = now).startAt
        val bakeAt = config.bakeAt ?: timeCalculator.nextAt(DINNER_TIME, notBefore = now + preparation)
        val startAt = config.timeline(bakeAt).startAt
        val breakdown = config.calculate()
        return PizzaCalculatorUiState(
            config = config,
            breakdown = breakdown,
            yeastPercent = config.yeastPercentOverride
                ?: if (config.usesBiga) Biga.FRESH_YEAST_PERCENT else breakdown.yeastPercent,
            startAt = startAt,
            bakeAt = bakeAt,
            isStartInPast = startAt < now,
        )
    }

    /** A yeast dose means something else in a biga, and an untouched schedule should fit the new method. */
    private fun NapoletanaInput.withPreferment(mode: PrefermentMode): NapoletanaInput {
        if (mode == prefermentMode) return this
        val isUntouched = fermentation == NapoletanaInput.defaultFermentation(prefermentMode)
        return copy(
            prefermentMode = mode,
            yeastPercentOverride = null,
            fermentation = if (isUntouched) NapoletanaInput.defaultFermentation(mode) else fermentation,
        )
    }

    /** Long fermentations need tiny doses, where a coarse step would skip most of the choices. */
    private fun yeastStep(percent: Double): Double = if (percent < 0.2) 0.01 else 0.05

    private fun startingStyle(plannerId: String): PizzaStyle =
        if (plannerId == TegliaPlannerDescriptor.ID) PizzaStyle.TEGLIA else PizzaStyle.NAPOLETANA

    private companion object {
        val DINNER_TIME = LocalTime(19, 0)
        val YEAST_PERCENT = NapoletanaInput.YEAST_PERCENT
    }
}
