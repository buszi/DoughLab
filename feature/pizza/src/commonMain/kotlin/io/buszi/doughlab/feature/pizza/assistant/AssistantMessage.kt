package io.buszi.doughlab.feature.pizza.assistant

import io.buszi.doughlab.core.ai.assistant.AssistantReply

/** @property reply null while waiting for it. */
data class AssistantMessage(val prompt: String, val reply: AssistantReply? = null)
