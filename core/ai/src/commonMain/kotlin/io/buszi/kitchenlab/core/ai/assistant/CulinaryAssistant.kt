package io.buszi.kitchenlab.core.ai.assistant

/** Answers questions about a saved plan in plain language, using the same use cases as other AI integrations. */
interface CulinaryAssistant {
    /** False if this device can never run the assistant. If true, it may still need setting up. */
    val isSupported: Boolean

    /**
     * Remembers the conversation about the plan until [endConversation]. Reports problems as a reply instead of throwing.
     *
     * @param planId the saved plan the user is looking at.
     * @param confirm asks the user before anything changes. Returns whether they agreed.
     */
    suspend fun ask(prompt: String, planId: String, confirm: suspend (AssistantAction) -> Boolean): AssistantReply

    fun endConversation(planId: String)
}
