package io.buszi.doughlab.core.ai.assistant

import org.koin.core.annotation.Single

/** Stands in until a platform provides a real assistant. */
@Single(binds = [CulinaryAssistant::class])
internal class UnavailableAssistant : CulinaryAssistant {
    override suspend fun ask(prompt: String, activePlanId: String?): AssistantReply = AssistantReply.Unavailable
}
