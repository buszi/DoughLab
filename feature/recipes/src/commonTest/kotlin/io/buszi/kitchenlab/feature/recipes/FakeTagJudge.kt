package io.buszi.kitchenlab.feature.recipes

import io.buszi.kitchenlab.core.ai.tagging.TagJudge

/** Without an [answer], the phone has no AI. */
internal class FakeTagJudge(var answer: (suspend (recipe: String, tagName: String) -> Float)? = null) : TagJudge {
    override suspend fun prepare() = answer != null
    override suspend fun judge(recipe: String, tagNames: List<String>) = tagNames.map { answer!!(recipe, it) }
}
