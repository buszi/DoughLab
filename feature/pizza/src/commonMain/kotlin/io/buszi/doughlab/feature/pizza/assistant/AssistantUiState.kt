package io.buszi.doughlab.feature.pizza.assistant

data class AssistantUiState(val messages: List<AssistantMessage> = emptyList()) {
    val isWaiting: Boolean get() = messages.lastOrNull()?.let { it.reply == null } ?: false
}
