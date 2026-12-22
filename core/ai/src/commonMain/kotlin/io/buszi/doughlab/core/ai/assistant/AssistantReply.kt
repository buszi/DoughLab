package io.buszi.doughlab.core.ai.assistant

sealed interface AssistantReply {
    data class Text(val text: String) : AssistantReply

    data class Problem(val problem: AssistantProblem) : AssistantReply
}
