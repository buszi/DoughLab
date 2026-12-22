package io.buszi.doughlab.core.planner.calculator

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.buszi.doughlab.core.database.repository.PlanRepository
import io.buszi.doughlab.core.math.dough.EditableDoughConfig
import io.buszi.doughlab.core.math.yeast.YeastEstimator
import io.buszi.doughlab.core.model.time.TimeCalculator
import kotlin.time.Duration.Companion.minutes
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

/** @param mutableConfig the inputs. Comes from Respawn, so that they survive process death. */
abstract class CalculatorViewModel<C : EditableDoughConfig<C>>(
    private val mutableConfig: MutableStateFlow<C>,
    private val planRepository: PlanRepository,
    private val timeCalculator: TimeCalculator,
) : ViewModel() {

    private val mutableUiState = MutableStateFlow(createState(mutableConfig.value))
    val uiState: StateFlow<CalculatorUiState<C>> = mutableUiState.asStateFlow()

    private val savedPlans = Channel<String>(Channel.BUFFERED)

    /** Ids of plans as they are saved, each delivered once. */
    val savedPlanIds: Flow<String> = savedPlans.receiveAsFlow()

    private var isSaving = false

    fun onEvent(event: CalculatorEvent) {
        val state = mutableUiState.value
        update { config ->
            when (event) {
                is CalculatorEvent.UpdateFermentation -> config.withFermentation(event.change(config.fermentation))
                CalculatorEvent.IncreaseYeast -> config.withYeastPercent(state.yeastPercent.stepYeast(1))
                CalculatorEvent.DecreaseYeast -> config.withYeastPercent(state.yeastPercent.stepYeast(-1))
                CalculatorEvent.ResetYeast -> config.withYeastPercent(null)
                is CalculatorEvent.MoveBakeDay -> config.withBakeAt(timeCalculator.plusDays(state.bakeAt, event.days))
                is CalculatorEvent.MoveBakeTime -> config.withBakeAt(state.bakeAt + event.minutes.minutes)
            }
        }
    }

    fun update(change: (C) -> C) {
        mutableConfig.value = change(mutableConfig.value)
        mutableUiState.value = createState(mutableConfig.value)
    }

    fun savePlan(title: String) {
        if (isSaving) return
        isSaving = true
        // Fixes the suggested bake time, which would otherwise move on.
        val state = mutableUiState.value
        val draft = state.config.toDraft(title, state.bakeAt)
        viewModelScope.launch {
            try {
                savedPlans.send(planRepository.createPlan(draft))
            } finally {
                isSaving = false
            }
        }
    }

    private fun createState(config: C): CalculatorUiState<C> =
        calculatorUiState(config, bakeAt = config.bakeAt ?: config.suggestedBakeAt(timeCalculator), now = timeCalculator.now())

    /** Long fermentations need tiny doses, where a coarse step would skip most of the choices. */
    private fun Double.stepYeast(sign: Int): Double =
        step(sign * if (this < 0.2) 0.01 else 0.05, YeastEstimator.FRESH_PERCENT)
}
