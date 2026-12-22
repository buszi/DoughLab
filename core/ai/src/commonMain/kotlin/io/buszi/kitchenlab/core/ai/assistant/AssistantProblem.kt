package io.buszi.kitchenlab.core.ai.assistant

/** Why the assistant couldn't answer. */
enum class AssistantProblem {
    /** The model has to be turned on in the phone's settings, or the phone doesn't have it. */
    NOT_SET_UP,

    /** The model is being downloaded. */
    DOWNLOADING,

    /** The phone is using the model for something else, or the app has used it too much. */
    BUSY,
    FAILED,
}
