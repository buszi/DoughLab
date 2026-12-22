package io.buszi.doughlab.core.ai.assistant

sealed interface AssistantReply {
    data class Text(val text: String) : AssistantReply

    /** There is no assistant behind the app, or it can't be reached. */
    data object Unavailable : AssistantReply
}
