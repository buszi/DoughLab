package io.buszi.kitchenlab.feature.recipes.tags

import io.buszi.kitchenlab.core.database.repository.RecipeTag
import io.buszi.kitchenlab.core.database.repository.TagRepository
import io.buszi.kitchenlab.core.model.text.withoutCaseAndDiacritics
import io.buszi.kitchenlab.core.recipe.model.BuiltInTag

/**
 * Whether a tag has this name already, compared as [TagRepository] does it.
 *
 * @param builtInNames as the user sees them.
 * @param exceptId the tag that is being renamed.
 */
internal fun List<RecipeTag>.hasName(name: String, builtInNames: Map<BuiltInTag, String>, exceptId: String? = null): Boolean {
    val searched = name.trim().replace(Regex("\\s+"), " ").withoutCaseAndDiacritics()
    return any { tag ->
        val existing = when (tag) {
            is RecipeTag.BuiltIn -> builtInNames[tag.tag]
            is RecipeTag.Own -> tag.name
        }
        tag.id != exceptId && existing?.withoutCaseAndDiacritics() == searched
    }
}
