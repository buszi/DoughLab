package io.buszi.kitchenlab.assistant

import android.util.Log
import androidx.appfunctions.AppFunctionException
import com.google.mlkit.genai.agent.AgentTool
import io.buszi.kitchenlab.core.ai.assistant.AssistantAction

/**
 * One of the app's functions, used in a conversation about the plan [planId]. The model calls that plan
 * [OPEN_PLAN], because small models make mistakes when copying long IDs.
 *
 * @param confirm asks the user before the function changes anything.
 */
class PlanTool(
    private val function: AgentTool,
    private val planId: String,
    private val confirm: suspend (AssistantAction) -> Boolean,
) : AgentTool(function) {

    override suspend fun execute(args: Map<String, Any>): Map<String, Any?> {
        Log.i(TAG, "$name $args")
        val action = actionFor(args)
        if (action != null && !confirm(action)) return mapOf(ERROR to "The user said no. Nothing was changed.")
        // Only the open plan can be changed, because that is the one the user is asked about.
        val planArgs = if (action is AssistantAction.CheckIngredient) {
            args + mapOf("planId" to planId, "ingredientName" to action.name)
        } else {
            args
        }
        return try {
            function.execute(planArgs)
        } catch (e: AppFunctionException) {
            Log.w(TAG, "$name failed", e)
            // Lets the model correct itself or explain what's wrong.
            mapOf(ERROR to e.errorMessage)
        }
    }

    /** What calling the function would change, or null if nothing. */
    fun actionFor(args: Map<String, Any>): AssistantAction? = when (name) {
        SAVE_PLAN -> AssistantAction.SavePlan(args["title"].toString())
        UPDATE_INGREDIENT -> AssistantAction.CheckIngredient(
            name = cleanIngredientName(args["ingredientName"].toString()),
            checked = args["checked"].toString().toBoolean(),
        )
        else -> null
    }

    companion object {
        const val OPEN_PLAN = "open"

        /** The key of the message when a function wasn't carried out. */
        const val ERROR = "error"

        private const val TAG = "PlanTool"
        private const val SAVE_PLAN = "createAndSavePizzaPlan"
        private const val UPDATE_INGREDIENT = "updateIngredientChecked"

        /** The app's functions the model gets. The more there are, the more often it picks a wrong one. */
        val NAMES = setOf("calculatePizzaDough", SAVE_PLAN, UPDATE_INGREDIENT)

        private val AMOUNT = Regex("""[:,]?\s+\d+([.,]\d+)?\s*g\b.*$""")

        /** The model tends to copy the whole line of the plan, such as "- Flour: 619.31 g, not ticked". */
        fun cleanIngredientName(text: String) = text.trim().removePrefix("- ").replace(AMOUNT, "").trim()
    }
}
