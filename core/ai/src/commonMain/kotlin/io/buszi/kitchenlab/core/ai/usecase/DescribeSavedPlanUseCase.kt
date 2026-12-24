package io.buszi.kitchenlab.core.ai.usecase

import io.buszi.kitchenlab.core.ai.model.DoughAmounts
import io.buszi.kitchenlab.core.ai.model.PlanStep
import io.buszi.kitchenlab.core.database.repository.PlanRepository
import io.buszi.kitchenlab.core.database.repository.observeLastResultFor
import io.buszi.kitchenlab.core.math.dough.Biga
import io.buszi.kitchenlab.core.model.plan.SavedPlanSummary
import io.buszi.kitchenlab.core.model.result.CookingResult
import io.buszi.kitchenlab.core.model.time.TimeCalculator
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant
import kotlinx.coroutines.flow.first
import org.koin.core.annotation.Factory

/**
 * Writes down everything about a saved plan for a language model, so that it doesn't have to look the plan up.
 * The text is in English, with the names of ingredients and steps as the user sees them.
 */
@Factory
class DescribeSavedPlanUseCase(
    private val getPlan: GetSavedPlanUseCase,
    private val getChecklist: GetSavedPlanChecklistUseCase,
    private val planRepository: PlanRepository,
    private val timeCalculator: TimeCalculator,
) {
    /** @throws NoSuchElementException if the plan doesn't exist or can't be read. */
    suspend operator fun invoke(planId: String): String {
        val plan = getPlan(planId)
        val dough = plan.dough
        val lastBake = planRepository.observePlan(plan.planId).first()?.let { planRepository.observeLastResultFor(it).first() }
        return buildString {
            appendLine("Title: ${plan.title}")
            if (plan.summary.isNotEmpty()) appendLine("Summary: ${plan.summary}")
            plan.startAt?.let { appendLine("Start: ${format(it)}") }
            plan.bakeAt?.let { appendLine("Bake: ${format(it)}") }
                ?: appendLine("This is a saved plan and not a bake, so it has no dates. The user picks them with the \"Start baking\" button.")
            lastBake?.let { appendLine(lastResultText(it)) }
            appendLine("Whole dough: ${format(dough.totalDoughGrams)} g, hydration ${format(dough.hydrationPercent)}%")
            if (dough.doughPerPanGrams.isNotEmpty()) {
                appendLine("Dough for each pan: ${dough.doughPerPanGrams.joinToString { "${format(it)} g" }}")
            }
            appendLine("To weigh for the whole dough: ${format(dough.total)}")
            dough.biga?.let {
                appendLine("Biga, mixed first: ${format(it)}")
                appendLine("Added to the ripe biga: ${format(dough.finalDough)}")
            }
            appendLine(if (dough.doughPerPanGrams.isEmpty()) "Pizzas:" else "Pans:")
            plan.toppings.forEachIndexed { index, set ->
                val toppings = set.toppings.map { (name, grams) -> if (grams > 0) "$name ${format(grams)} g" else name }
                appendLine("- ${index + 1}, ${set.name}: ${toppings.joinToString()}")
            }
            val isBaking = plan.bakeAt != null
            val ticks = if (isBaking) "the only things to tick" else "which can be ticked only after \"Start baking\""
            appendLine("Shopping list for all of them, $ticks. Dough ingredients and staples aren't on it:")
            getChecklist(planId).items.forEach { item ->
                val amount = if (item.amountGrams > 0) ": ${format(item.amountGrams)} g" else ""
                val tick = when {
                    !isBaking -> ""
                    item.isChecked -> ", ticked"
                    else -> ", not ticked"
                }
                appendLine("- ${item.name}$amount$tick")
            }
            if (plan.steps.isNotEmpty()) {
                appendLine("Steps:")
                plan.steps.forEach { appendLine("- ${format(it)}") }
            }
        }.trim()
    }

    /** On one line, so that nothing in the note looks like another part of the plan. */
    private fun lastResultText(bake: SavedPlanSummary): String {
        val date = bake.bakedAt?.let { " on ${format(it)}" }.orEmpty()
        val rating = bake.result.rating?.let { "rated $it out of ${CookingResult.RATINGS.last}" }
        val note = bake.result.note.split(Regex("\\s+")).joinToString(" ").ifBlank { null }?.let { "the user's note says \"$it\"" }
        return "Last time this plan was baked$date: ${listOfNotNull(rating, note).joinToString()}"
    }

    private fun format(step: PlanStep): String {
        val startAt = step.startAt
        val duration = step.durationMinutes
        val time = when {
            startAt != null -> format(startAt) + duration?.let { " to ${format(startAt + it.minutes)}" }.orEmpty()
            duration != null -> format(duration.minutes)
            else -> null
        }
        val temperature = step.temperatureCelsius?.let { "${format(it)} °C" }
        val details = listOfNotNull(time, temperature).joinToString()
        return if (details.isEmpty()) step.title else "${step.title}: $details"
    }

    private fun format(amounts: DoughAmounts) = listOf(
        "flour" to amounts.flourGrams,
        "water" to amounts.waterGrams,
        "salt" to amounts.saltGrams,
        "fresh yeast" to amounts.freshYeastGrams,
        "olive oil" to amounts.oliveOilGrams,
    ).filter { (_, grams) -> grams > 0 }.joinToString { (name, grams) -> "$name ${format(grams)} g" }

    /** Not localized, because only the model reads it. */
    private fun format(number: Double) = number.toString().removeSuffix(".0")

    /** "1h 40m" */
    private fun format(duration: Duration) = duration.toString()

    private fun format(instant: Instant) = timeCalculator.toLocal(instant).toModelText()
}
