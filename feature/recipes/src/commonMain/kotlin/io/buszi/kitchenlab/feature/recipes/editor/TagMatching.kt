package io.buszi.kitchenlab.feature.recipes.editor

import io.buszi.kitchenlab.core.database.repository.RecipeTag
import io.buszi.kitchenlab.core.model.text.withoutCaseAndDiacritics
import io.buszi.kitchenlab.core.recipe.imported.ImportedRecipe
import io.buszi.kitchenlab.core.recipe.model.BuiltInTag
import io.buszi.kitchenlab.feature.recipes.editor.model.PastedTags

/**
 * Looks for the tags that weren't written by their keys among the user's own and the names of built-in ones.
 *
 * @param builtInNames as the user sees them.
 */
internal fun ImportedRecipe.matchTags(ownTags: List<RecipeTag.Own>, builtInNames: Map<BuiltInTag, String>): PastedTags {
    val written = unknownTags.distinctBy { it.withoutCaseAndDiacritics() }
    val writtenNames = written.map { it.withoutCaseAndDiacritics() }.toSet()
    val builtIn = BuiltInTag.entries.filter { it in builtInTags || builtInNames[it]?.withoutCaseAndDiacritics() in writtenNames }
    val own = ownTags.filter { it.name.withoutCaseAndDiacritics() in writtenNames }
    val found = (builtIn.mapNotNull { builtInNames[it] } + own.map { it.name }).map { it.withoutCaseAndDiacritics() }.toSet()
    return PastedTags(
        known = builtIn.map { RecipeTag.BuiltIn(it) } + own,
        unknown = written.filter { it.withoutCaseAndDiacritics() !in found },
    )
}
