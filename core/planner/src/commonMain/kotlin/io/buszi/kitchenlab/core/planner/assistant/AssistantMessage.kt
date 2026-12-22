package io.buszi.kitchenlab.core.planner.assistant

import io.buszi.kitchenlab.core.ai.assistant.AssistantReply

/** @property reply null while waiting for it. */
data class AssistantMessage(val prompt: String, val reply: AssistantReply? = null)
