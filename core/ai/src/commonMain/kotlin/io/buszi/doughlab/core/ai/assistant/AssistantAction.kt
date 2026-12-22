package io.buszi.doughlab.core.ai.assistant

/** A change the assistant wants to make. */
sealed interface AssistantAction {
    data class SavePlan(val title: String) : AssistantAction

    data class CheckIngredient(val name: String, val checked: Boolean) : AssistantAction
}
