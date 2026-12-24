package io.buszi.kitchenlab.core.recipe.imported

import io.buszi.kitchenlab.core.recipe.model.BuiltInTag
import io.buszi.kitchenlab.core.recipe.model.Quantity
import io.buszi.kitchenlab.core.recipe.model.Recipe
import io.buszi.kitchenlab.core.recipe.model.RecipeIngredient
import io.buszi.kitchenlab.core.recipe.model.RecipeStep
import io.buszi.kitchenlab.core.recipe.model.ScalableText
import io.buszi.kitchenlab.core.recipe.model.TextPart
import io.buszi.kitchenlab.core.recipe.scaling.DisplayUnit
import io.buszi.kitchenlab.core.recipe.scaling.exact
import kotlin.math.roundToLong

/**
 * Writes a recipe in the format that [RecipeTextReader] reads, so that Gemini can change it.
 *
 * Reading it back gives the same recipe, except that line breaks inside a text become spaces, the characters that
 * mark something in the format are replaced, and amounts are rounded as in the editor.
 */
object RecipeTextWriter {

    /**
     * @param recipe as it is saved, never a scaled one.
     * @param tags those of the recipe. Its other tags are the user's own, which Gemini doesn't know.
     */
    fun write(recipe: Recipe, tags: Set<BuiltInTag>): String = buildString {
        appendLine("# ${recipe.title.cleaned().trimStart('#', ' ')}")
        appendLine("servings: ${recipe.servings.toText(decimals = 0)}")
        if (recipe.description.isNotBlank()) appendLine("description: ${recipe.description.cleaned()}")
        if (tags.isNotEmpty()) appendLine("tags: ${tags.sorted().joinToString { it.key }}")

        appendLine()
        appendLine("## Ingredients")
        for (section in recipe.ingredientSections) {
            appendHeading(section.title)
            section.ingredients.forEach { appendLine(it.toLine(isMain = it.id == recipe.mainIngredientId)) }
        }

        appendLine()
        appendLine("## Steps")
        var number = 1
        for (section in recipe.stepSections) {
            appendHeading(section.title)
            section.steps.forEach { appendLine(it.toLine(number++)) }
        }
    }.trimEnd()

    private fun StringBuilder.appendHeading(title: String?) {
        if (!title.isNullOrBlank()) appendLine("### ${title.cleaned().trimStart('#', ' ')}")
    }

    private fun RecipeIngredient.toLine(isMain: Boolean): String {
        val amount = when (val quantity = quantity) {
            is Quantity.Amount -> quantity.toText()
            is Quantity.TextOnly -> quantity.text.cleaned()
        }
        val noteText = note.toMarkedText()
        val fields = listOf(name.cleaned(), amount, noteText).dropLastWhile { it.isEmpty() }
        return "- " + (if (isMain) fields + "main" else fields).joinToString(" | ")
    }

    private fun RecipeStep.toLine(number: Int): String {
        val texts = listOf(title.cleaned(), text.toMarkedText())
        return "$number. " + texts.filterIndexed { index, text -> index > 0 || text.isNotEmpty() }.joinToString(" | ")
    }

    /** With `{ }` around the amounts that scale. */
    private fun ScalableText.toMarkedText(): String = parts.joinToString("") { part ->
        when (part) {
            is TextPart.Plain -> part.text.withoutMarks()
            is TextPart.Measured -> {
                val written = requireNotNull(part.written) { "Only a recipe that isn't scaled can be written" }
                if (part.scales) "{$written}" else written
            }
        }
    }.onOneLine()

    private fun Quantity.Amount.toText(): String {
        val amount = exact()
        val decimals = when (amount.unit) {
            // With three, "1.125 g" would be read as a thousand.
            DisplayUnit.GRAM, DisplayUnit.MILLILITER -> 2
            DisplayUnit.KILOGRAM, DisplayUnit.LITER -> 5
            else -> 3
        }
        val numbers = listOfNotNull(amount.from, amount.to).joinToString("-") { it.toText(decimals) }
        return "$numbers ${amount.unit.spelling}".trimEnd()
    }

    private val DisplayUnit.spelling: String
        get() = when (this) {
            DisplayUnit.GRAM -> "g"
            DisplayUnit.KILOGRAM -> "kg"
            DisplayUnit.MILLILITER -> "ml"
            DisplayUnit.LITER -> "l"
            DisplayUnit.PIECE -> "pcs"
            DisplayUnit.CLOVE -> "cloves"
            DisplayUnit.TEASPOON -> "tsp"
            DisplayUnit.TABLESPOON -> "tbsp"
            DisplayUnit.NONE -> ""
        }

    /** With a point in every language, and never in the scientific notation of [Double.toString]. */
    private fun Double.toText(decimals: Int): String {
        var scale = 1L
        repeat(decimals) { scale *= 10 }
        // The least that can be written, since an amount of 0 can't be read.
        val scaled = (this * scale).roundToLong().coerceAtLeast(1)
        val fraction = (scaled % scale).toString().padStart(decimals, '0').trimEnd('0')
        return if (fraction.isEmpty()) "${scaled / scale}" else "${scaled / scale}.$fraction"
    }

    private fun String.cleaned() = withoutMarks().onOneLine()

    private fun String.withoutMarks() = replace('|', '/').replace('{', '(').replace('}', ')')

    private fun String.onOneLine() = replace(Regex("\\s*\\n\\s*"), " ").trim()
}
