package io.buszi.doughlab.core.planner.assistant

import io.buszi.doughlab.core.ai.assistant.AssistantReply

/** @property reply null while waiting for it. */
data class AssistantMessage(val prompt: String, val reply: AssistantReply? = null)
