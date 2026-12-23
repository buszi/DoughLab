package io.buszi.kitchenlab.core.ai

import io.buszi.kitchenlab.core.ai.tagging.TagJudge

/** @param answer null if it can't tell. */
class FakeTagJudge(
    private val isAvailable: Boolean = true,
    private val answer: suspend (recipe: String, tagName: String) -> Float? = { _, _ -> 0f },
) : TagJudge {
    val askedTags = mutableListOf<List<String>>()

    override suspend fun prepare() = isAvailable

    override suspend fun judge(recipe: String, tagNames: List<String>): List<Float>? {
        askedTags += tagNames
        return tagNames.map { answer(recipe, it) ?: return null }
    }
}
