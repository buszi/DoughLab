package io.buszi.kitchenlab.core.ai.assistant

sealed interface AssistantReply {
    data class Text(val text: String) : AssistantReply

    /** What became of the changes the assistant wanted to make, when it has nothing to add. */
    data class Changes(val done: List<AssistantAction>, val notDone: List<AssistantAction>) : AssistantReply

    data class Problem(val problem: AssistantProblem) : AssistantReply
}
