package io.buszi.kitchenlab.core.ai.assistant

/** A change the assistant wants to make. */
sealed interface AssistantAction {
    /** The plan or ingredient it changes. */
    val name: String

    data class SavePlan(override val name: String) : AssistantAction

    data class CheckIngredient(override val name: String, val checked: Boolean) : AssistantAction
}
