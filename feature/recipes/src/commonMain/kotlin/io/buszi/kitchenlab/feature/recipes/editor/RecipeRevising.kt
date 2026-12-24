package io.buszi.kitchenlab.feature.recipes.editor

import io.buszi.kitchenlab.core.database.repository.RecipeTag
import io.buszi.kitchenlab.core.recipe.imported.ImportProblemKind
import io.buszi.kitchenlab.core.recipe.imported.ImportedRecipe
import io.buszi.kitchenlab.core.recipe.imported.RecipeChangePrompt
import io.buszi.kitchenlab.core.recipe.imported.RecipeTextReader
import io.buszi.kitchenlab.core.recipe.imported.RecipeTextWriter
import io.buszi.kitchenlab.core.recipe.imported.changesFrom
import io.buszi.kitchenlab.core.recipe.model.BuiltInTag
import io.buszi.kitchenlab.feature.recipes.editor.model.PastedTags
import io.buszi.kitchenlab.feature.recipes.editor.model.RecipeDraft
import io.buszi.kitchenlab.feature.recipes.editor.model.RecipeRevision

/** What to paste in Gemini to change this saved recipe. */
internal fun RecipeDraft.changePrompt(): String = RecipeChangePrompt.write(toUnfinishedRecipe(), tagIds.mapNotNull(BuiltInTag::fromKey).toSet())

/** Gemini's answer, without mistaking something it left out for a change. [saved] is the recipe it was asked to change. */
internal fun ImportedRecipe.asRevisionOf(saved: RecipeDraft) = copy(
    description = description.ifBlank { saved.description.trim() },
    // The user has chosen to have none.
    problems = if (saved.validMainIngredientId == null) problems.filter { it.kind != ImportProblemKind.NO_MAIN_INGREDIENT } else problems,
)

/** The tags that stay whatever Gemini wrote: those it doesn't know, or all if it wrote none. */
internal fun ImportedRecipe.keptTagIds(saved: RecipeDraft): Set<String> =
    if (builtInTags.isEmpty() && unknownTags.isEmpty()) saved.tagIds else saved.tagIds.filter { BuiltInTag.fromKey(it) == null }.toSet()

internal fun PastedTags.withKept(ids: Set<String>, ownTags: List<RecipeTag.Own>): PastedTags {
    val all = known.map { it.id }.toSet() + ids
    return copy(known = BuiltInTag.entries.filter { it.key in all }.map { RecipeTag.BuiltIn(it) } + ownTags.filter { it.id in all })
}

/** @param tags those the recipe would have. */
internal fun ImportedRecipe.revisionOf(saved: RecipeDraft, tags: PastedTags): RecipeRevision {
    // Written the same way as the answer, so that rounding isn't taken for a change.
    val before = requireNotNull(RecipeTextReader.read(RecipeTextWriter.write(saved.toUnfinishedRecipe(), emptySet())))
    val tagIds = tags.known.map { it.id }.toSet()
    return RecipeRevision(
        changes = changesFrom(before),
        addedTags = tags.known.filter { it.id !in saved.tagIds },
        removedTags = BuiltInTag.entries.filter { it.key in saved.tagIds && it.key !in tagIds }.map { RecipeTag.BuiltIn(it) },
    )
}
