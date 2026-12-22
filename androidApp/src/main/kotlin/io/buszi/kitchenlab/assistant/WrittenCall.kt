package io.buszi.kitchenlab.assistant

/** A function call the model wrote into its answer instead of making it. */
data class WrittenCall(val name: String, val args: Map<String, Any>)
