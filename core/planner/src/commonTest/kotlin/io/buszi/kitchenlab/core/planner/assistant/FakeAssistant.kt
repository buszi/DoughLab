package io.buszi.kitchenlab.core.planner.assistant

import io.buszi.kitchenlab.core.ai.assistant.AssistantAction
import io.buszi.kitchenlab.core.ai.assistant.AssistantReply
import io.buszi.kitchenlab.core.ai.assistant.CulinaryAssistant

/** Records the questions, each with its plan, and answers them with [reply]. */
class FakeAssistant(
    private val reply: suspend (prompt: String, confirm: suspend (AssistantAction) -> Boolean) -> AssistantReply =
        { _, _ -> error("Not used") },
) : CulinaryAssistant {
    val asked = mutableListOf<Pair<String, String>>()

    override val isSupported = true

    override suspend fun ask(
        prompt: String,
        planId: String,
        confirm: suspend (AssistantAction) -> Boolean,
    ): AssistantReply {
        asked += prompt to planId
        return reply(prompt, confirm)
    }

    override fun endConversation(planId: String) = Unit
}
