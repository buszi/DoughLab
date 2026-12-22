package io.buszi.doughlab.core.ai.assistant

/** Answers questions in plain language, using the same use cases as other AI integrations. */
interface CulinaryAssistant {
    /**
     * Reports problems as a reply instead of throwing.
     *
     * @param activePlanId the saved plan the user is looking at, if any.
     */
    suspend fun ask(prompt: String, activePlanId: String?): AssistantReply
}
