package io.buszi.kitchenlab.core.ai.tagging

/** The AI that says which tags fit a recipe. It reports problems in its answers instead of throwing. */
interface TagJudge {
    /** Waits until the AI can be used, which may take a download. Returns false if this phone can't use it now. */
    suspend fun prepare(): Boolean

    /**
     * @param recipe the whole recipe as text.
     * @param tagNames as the user sees them, at most [MAX_TAGS].
     * @return how likely each tag fits, from 0 to 1 in the order of [tagNames], or null if the AI couldn't tell.
     */
    suspend fun judge(recipe: String, tagNames: List<String>): List<Float>?

    companion object {
        /** With 20, a whole recipe was too large for Gemini Nano. */
        const val MAX_TAGS = 5
    }
}
