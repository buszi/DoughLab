package io.buszi.kitchenlab.core.recipe.imported

/** Steps with at least this share of words in common are one step that was rewritten. */
private const val SIMILAR_STEPS = 0.5

/** Compares two recipes as they are written, so [old] should come from [RecipeTextWriter] if it is a saved one. */
fun ImportedRecipe.changesFrom(old: ImportedRecipe): RecipeChanges {
    val newIngredients = ingredients.placed<ImportedLine.Ingredient>()
    val oldIngredients = old.ingredients.placed<ImportedLine.Ingredient>()
    // The same ingredient can be in several sections.
    val ingredientPairs = match(
        newIngredients,
        oldIngredients,
        { a, b -> a.line.name == b.line.name && a.section == b.section },
        { a, b -> a.line.name == b.line.name },
    )
    val newSteps = steps.placed<ImportedLine.Step>()
    val oldSteps = old.steps.placed<ImportedLine.Step>()
    val stepPairs = match(
        newSteps,
        oldSteps,
        { a, b -> a.line.isLike(b.line) },
        { a, b -> a.line.title.isNotBlank() && a.line.title == b.line.title && a.section == b.section },
        { a, b -> a.line.title.isNotBlank() && a.line.title == b.line.title },
        { a, b -> a.line.words().similarityTo(b.line.words()) >= SIMILAR_STEPS },
    )
    val pairs: Map<Placed<out ImportedLine>, Placed<out ImportedLine>> = ingredientPairs + stepPairs
    return RecipeChanges(
        oldTitle = old.title.takeIf { it != title },
        oldServings = old.servings.takeIf { it != servings },
        oldDescription = old.description.takeIf { it != description },
        oldMainIngredient = old.mainIngredient?.name.orEmpty().takeIf { it != mainIngredient?.name.orEmpty() },
        addedLines = (newIngredients + newSteps).filter { it !in pairs }.map { it.line.number }.toSet(),
        changedLines = pairs.filter { (new, old) -> !new.line.isLike(old.line) }.entries.associate { (new, old) -> new.line.number to old.line },
        removedIngredients = (oldIngredients - ingredientPairs.values.toSet()).map { it.line },
        removedSteps = (oldSteps - stepPairs.values.toSet()).map { it.line },
        isRearranged = isRearranged(ingredients, old.ingredients, ingredientPairs) || isRearranged(steps, old.steps, stepPairs),
    )
}

/** @property section null before the first heading. */
private data class Placed<T : ImportedLine>(val line: T, val section: String?)

private inline fun <reified T : ImportedLine> List<ImportedLine>.placed(): List<Placed<T>> {
    var section: String? = null
    return mapNotNull { line ->
        if (line is ImportedLine.Heading) section = line.title
        (line as? T)?.let { Placed(it, section) }
    }
}

/** Finds the old line of each new one. Earlier [rules] go first for all lines, so that a vague match never takes an exact one. */
private fun <T : ImportedLine> match(new: List<Placed<T>>, old: List<Placed<T>>, vararg rules: (Placed<T>, Placed<T>) -> Boolean): Map<Placed<T>, Placed<T>> {
    val pairs = mutableMapOf<Placed<T>, Placed<T>>()
    val left = old.toMutableList()
    for (rule in rules) {
        for (line in new) {
            if (line in pairs) continue
            val found = left.firstOrNull { rule(line, it) } ?: continue
            pairs[line] = found
            left -= found
        }
    }
    return pairs
}

/** Whether they say the same. The main ingredient belongs to the whole recipe, so it isn't compared here. */
private fun ImportedLine.isLike(other: ImportedLine): Boolean = when (this) {
    is ImportedLine.Heading -> other is ImportedLine.Heading && title == other.title
    is ImportedLine.Ingredient -> other is ImportedLine.Ingredient && name == other.name && quantity == other.quantity && note == other.note
    is ImportedLine.Step -> other is ImportedLine.Step && title == other.title && text == other.text
}

private fun ImportedLine.Step.words(): Set<String> = "$title ${text.written}".lowercase().split(Regex("[^\\p{L}\\d]+")).filter { it.isNotEmpty() }.toSet()

private fun Set<String>.similarityTo(other: Set<String>): Double {
    val all = (this + other).size
    return if (all == 0) 0.0 else intersect(other).size.toDouble() / all
}

private fun <T : ImportedLine> isRearranged(new: List<ImportedLine>, old: List<ImportedLine>, pairs: Map<Placed<T>, Placed<T>>): Boolean {
    val oldNumbers = pairs.entries.associate { (newLine, oldLine) -> newLine.line.number to oldLine.line.number }
    fun List<ImportedLine>.outline(numberOf: (ImportedLine) -> Int?) = mapNotNull { if (it is ImportedLine.Heading) it.title else numberOf(it) }
    val kept = oldNumbers.values.toSet()
    return new.outline { oldNumbers[it.number] } != old.outline { line -> line.number.takeIf { it in kept } }
}
