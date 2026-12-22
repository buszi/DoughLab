package io.buszi.doughlab.assistant

import android.util.Log
import androidx.appfunctions.AppFunctionException
import com.google.mlkit.genai.agent.AgentTool
import io.buszi.doughlab.core.ai.assistant.AssistantAction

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
        // Only the open plan can be changed, because that is the one the user is asked about.
        val planArgs = if (name == UPDATE_INGREDIENT) args + ("planId" to planId) else args
        val action = when (name) {
            SAVE_PLAN -> AssistantAction.SavePlan(title = args["title"].toString())
            UPDATE_INGREDIENT -> AssistantAction.CheckIngredient(
                name = args["ingredientName"].toString(),
                checked = args["checked"].toString().toBoolean(),
            )
            else -> null
        }
        if (action != null && !confirm(action)) return mapOf("error" to "The user said no. Nothing was changed.")
        return try {
            function.execute(planArgs)
        } catch (e: AppFunctionException) {
            Log.w(TAG, "$name failed", e)
            // Lets the model correct itself or explain what's wrong.
            mapOf("error" to e.errorMessage)
        }
    }

    companion object {
        const val OPEN_PLAN = "open"

        private const val TAG = "PlanTool"
        private const val SAVE_PLAN = "createAndSavePizzaPlan"
        private const val UPDATE_INGREDIENT = "updateIngredientChecked"

        /** The app's functions the model gets. The more there are, the more often it picks a wrong one. */
        val NAMES = setOf("calculatePizzaDough", SAVE_PLAN, UPDATE_INGREDIENT)
    }
}
