package io.buszi.kitchenlab.feature.recipes.editor

import io.buszi.kitchenlab.core.database.repository.RecipeTag
import io.buszi.kitchenlab.core.recipe.imported.ImportedLine
import io.buszi.kitchenlab.core.recipe.imported.ImportedRecipe
import io.buszi.kitchenlab.core.recipe.model.IngredientSection
import io.buszi.kitchenlab.core.recipe.model.Quantity
import io.buszi.kitchenlab.core.recipe.model.Recipe
import io.buszi.kitchenlab.core.recipe.model.RecipeIngredient
import io.buszi.kitchenlab.core.recipe.model.RecipeStep
import io.buszi.kitchenlab.core.recipe.model.StepSection
import io.buszi.kitchenlab.core.recipe.scaling.DisplayUnit
import io.buszi.kitchenlab.core.recipe.scaling.exact
import io.buszi.kitchenlab.core.recipe.text.retyped
import io.buszi.kitchenlab.core.ui.format.NumberFormat
import io.buszi.kitchenlab.feature.recipes.editor.model.DraftEntry
import io.buszi.kitchenlab.feature.recipes.editor.model.PastedTags
import io.buszi.kitchenlab.feature.recipes.editor.model.RecipeDraft
import kotlin.math.roundToInt
import kotlin.uuid.Uuid

internal fun newEntryId(): String = Uuid.random().toString()

/** @param format for the numbers in text fields. */
internal fun Recipe.toDraft(format: NumberFormat, tags: List<RecipeTag>) = RecipeDraft(
    isLoaded = true,
    title = title,
    servings = servings.roundToInt().toString(),
    ingredients = ingredientSections.flatMap { section ->
        listOfNotNull(section.title?.toHeading()) + section.ingredients.map { it.toEntry(format) }
    },
    steps = stepSections.flatMap { section ->
        listOfNotNull(section.title?.toHeading()) + section.steps.map { DraftEntry.Step(newEntryId(), it.title, it.text) }
    },
    mainIngredientId = mainIngredientId,
    description = description,
    tagIds = tags.map { it.id }.toSet(),
)

/**
 * Nothing is left out. What can't be saved yet is a [problem][RecipeDraft.problems] of the draft.
 *
 * @param tags without the unknown ones that the user has left out.
 */
internal fun ImportedRecipe.toDraft(format: NumberFormat, tags: PastedTags): RecipeDraft {
    val converted = (ingredients + steps).associateWith { it.toEntry(format) }
    val marked = ingredients.filter { it is ImportedLine.Ingredient && it.isMain }.map { converted.getValue(it) as DraftEntry.Ingredient }
    return RecipeDraft(
        isLoaded = true,
        hasChanges = true,
        title = title,
        servings = servings,
        ingredients = ingredients.map(converted::getValue),
        steps = steps.map(converted::getValue),
        mainIngredientId = (marked.firstOrNull { it.canBeMain } ?: marked.firstOrNull())?.id,
        unclearIds = converted.filterKeys { it.isUnclear }.values.mapTo(mutableSetOf()) { it.id },
        description = description,
        tagIds = tags.known.map { it.id }.toSet(),
        newTags = tags.unknown,
    )
}

private fun ImportedLine.toEntry(format: NumberFormat): DraftEntry = when (this) {
    is ImportedLine.Heading -> title.toHeading()
    is ImportedLine.Ingredient -> RecipeIngredient(newEntryId(), name, quantity, note).toEntry(format)
    is ImportedLine.Step -> DraftEntry.Step(newEntryId(), title, text)
}

/** Leaves out blank entries, and the tags, which are saved next to the recipe. Only for a draft without [problems][RecipeDraft.problems]. */
internal fun RecipeDraft.toRecipe() = Recipe(
    title = title.trim(),
    servings = requireNotNull(servingsNumber).toDouble(),
    ingredientSections = ingredients.sections { (it as DraftEntry.Ingredient).toIngredient() }.map { (title, items) -> IngredientSection(title, items) },
    stepSections = steps.sections { (it as DraftEntry.Step).toStep() }.map { (title, items) -> StepSection(title, items) },
    mainIngredientId = validMainIngredientId,
    description = description.trim(),
)

/** Also for a draft with [problems][RecipeDraft.problems], so only for finding out what kind of dish it is. */
internal fun RecipeDraft.toUnfinishedRecipe() = copy(
    servings = (servingsNumber ?: 1).toString(),
    ingredients = ingredients.map {
        if (it is DraftEntry.Ingredient && !it.isTextOnly && it.amount == null) it.copy(isTextOnly = true, words = it.from) else it
    },
).toRecipe()

private fun String.toHeading() = DraftEntry.Heading(newEntryId(), this)

private fun RecipeIngredient.toEntry(format: NumberFormat): DraftEntry.Ingredient {
    val entry = DraftEntry.Ingredient(id = id, name = name, note = note)
    return when (val quantity = quantity) {
        is Quantity.TextOnly -> entry.copy(isTextOnly = true, words = quantity.text)
        is Quantity.Amount -> {
            val amount = quantity.exact()
            entry.copy(
                from = format.formatField(amount.from, amount.unit),
                to = amount.to?.let { format.formatField(it, amount.unit) }.orEmpty(),
                unit = amount.unit,
            )
        }
    }
}

/** With enough decimals for saving to change nothing that could be measured. */
private fun NumberFormat.formatField(value: Double, unit: DisplayUnit): String {
    val decimals = when (unit) {
        // With three, "1.125" would be read as a thousand.
        DisplayUnit.GRAM, DisplayUnit.MILLILITER -> 2
        DisplayUnit.KILOGRAM, DisplayUnit.LITER -> 5
        else -> 3
    }
    return formatInput(value, decimals)
}

private fun DraftEntry.Ingredient.toIngredient() = RecipeIngredient(
    id = id,
    name = name.trim(),
    quantity = if (isTextOnly) Quantity.TextOnly(words.trim()) else requireNotNull(amount),
    note = note.retyped(note.written.trim()),
)

private fun DraftEntry.Step.toStep() = RecipeStep(title.trim(), text.retyped(text.written.trim()))

private fun <T> List<DraftEntry>.sections(convert: (DraftEntry) -> T): List<Pair<String?, List<T>>> {
    val sections = mutableListOf<Pair<String?, MutableList<T>>>(null to mutableListOf())
    for (entry in this) {
        if (entry.isBlank) continue
        if (entry is DraftEntry.Heading) sections += entry.title.trim() to mutableListOf() else sections.last().second += convert(entry)
    }
    return sections.filterNot { (title, items) -> title == null && items.isEmpty() }
}
