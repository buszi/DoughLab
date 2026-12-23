package io.buszi.kitchenlab.core.ai.usecase

import io.buszi.kitchenlab.core.model.text.withoutCaseAndDiacritics
import io.buszi.kitchenlab.core.recipe.model.Recipe

/** Stands in for the AI: whether the title or an ingredient contains the tag's name. */
internal fun isTagNamed(tagName: String, title: String, recipe: Recipe?): Boolean {
    val searched = tagName.withoutCaseAndDiacritics()
    return (listOf(title) + recipe?.ingredients.orEmpty().map { it.name }).any { searched in it.withoutCaseAndDiacritics() }
}
