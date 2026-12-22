package io.buszi.kitchenlab.core.planner.assistant

import io.buszi.kitchenlab.core.ai.assistant.AssistantAction

/** @property pendingAction what the assistant is waiting for the user to allow. */
data class AssistantUiState(
    val messages: List<AssistantMessage> = emptyList(),
    val pendingAction: AssistantAction? = null,
) {
    val isWaiting: Boolean get() = messages.lastOrNull()?.let { it.reply == null } ?: false
}
