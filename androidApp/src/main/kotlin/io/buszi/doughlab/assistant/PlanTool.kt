package io.buszi.doughlab.assistant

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
        val action = when (name.substringAfterLast('#')) {
            "createAndSavePizzaPlan" -> AssistantAction.SavePlan(title = args["title"].toString())
            "updateIngredientChecked" -> AssistantAction.CheckIngredient(
                name = args["ingredientName"].toString(),
                checked = args["checked"].toString().toBoolean(),
            )
            else -> null
        }
        if (action != null && !confirm(action)) return mapOf("error" to "The user said no. Nothing was changed.")
        return try {
            function.execute(args.mapValues { (key, value) -> withPlanId(key, value) })
        } catch (e: AppFunctionException) {
            // Lets the model correct itself or explain what's wrong.
            mapOf("error" to e.errorMessage)
        }
    }

    /** Only the open plan can be changed, because that is the one the user is asked about. */
    private fun withPlanId(key: String, value: Any): Any = when {
        key == "planId" -> planId
        key == "planTitleOrId" && value.toString().equals(OPEN_PLAN, ignoreCase = true) -> planId
        else -> value
    }

    companion object {
        const val OPEN_PLAN = "open"
    }
}
