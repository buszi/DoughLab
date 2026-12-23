package io.buszi.kitchenlab.core.database.repository

import io.buszi.kitchenlab.core.database.entity.TagEntity
import io.buszi.kitchenlab.core.model.text.withoutCaseAndDiacritics
import io.buszi.kitchenlab.core.recipe.model.BuiltInTag

/** Built-in tags in their own order, then the user's by name. Leaves out built-in ones this version doesn't know. */
internal fun List<TagEntity>.toRecipeTags(): List<RecipeTag> {
    val builtIn = mapNotNull { entity -> entity.builtInKey?.let(BuiltInTag::fromKey) }.sorted().map { RecipeTag.BuiltIn(it) }
    val own = mapNotNull { entity -> entity.name?.let { RecipeTag.Own(entity.id, it) } }
    return builtIn + own.sortedBy { it.name.withoutCaseAndDiacritics() }
}
