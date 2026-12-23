package io.buszi.kitchenlab.core.ai.usecase

import io.buszi.kitchenlab.core.ai.model.DescribedRecipe
import io.buszi.kitchenlab.core.database.repository.RecipeRepository
import io.buszi.kitchenlab.core.recipe.model.Quantity
import io.buszi.kitchenlab.core.recipe.model.Recipe
import io.buszi.kitchenlab.core.recipe.model.RecipeIngredient
import io.buszi.kitchenlab.core.recipe.model.RecipeUnit
import kotlinx.coroutines.flow.first
import org.koin.core.annotation.Factory

/**
 * Writes down all recipes for a language model. The labels are in English and the rest in the user's words.
 * Recipes that can't be read are left out.
 */
@Factory
class DescribeRecipesUseCase(private val recipeRepository: RecipeRepository) {

    suspend operator fun invoke(): List<DescribedRecipe> =
        recipeRepository.observeRecipes().first().mapNotNull { saved ->
            saved.recipe?.let { DescribedRecipe(saved.id, saved.title, describe(it)) }
        }

    private fun describe(recipe: Recipe) = buildString {
        appendLine("Title: ${recipe.title}")
        if (recipe.description.isNotBlank()) appendLine("Description: ${recipe.description}")
        appendLine("Servings: ${format(recipe.servings)}")
        appendLine("Ingredients:")
        recipe.ingredientSections.forEach { section ->
            section.title?.let { appendLine("$it:") }
            section.ingredients.forEach { appendLine("- ${format(it)}") }
        }
        appendLine("Steps:")
        recipe.stepSections.forEach { section ->
            section.title?.let { appendLine("$it:") }
            section.steps.forEach { step ->
                appendLine("- ${listOf(step.title, step.text.written).filter { it.isNotBlank() }.joinToString(": ")}")
            }
        }
    }.trim()

    private fun format(ingredient: RecipeIngredient): String {
        val amount = when (val quantity = ingredient.quantity) {
            is Quantity.Amount -> listOfNotNull(
                format(quantity.from) + quantity.to?.let { "-${format(it)}" }.orEmpty(),
                quantity.unit.label,
            ).joinToString(" ")
            is Quantity.TextOnly -> quantity.text
        }
        return listOf(ingredient.name, amount, ingredient.note.written).filter { it.isNotBlank() }.joinToString(", ")
    }

    private val RecipeUnit.label: String?
        get() = when (this) {
            RecipeUnit.GRAM -> "g"
            RecipeUnit.MILLILITER -> "ml"
            RecipeUnit.PIECE -> "pcs"
            RecipeUnit.CLOVE -> "cloves"
            RecipeUnit.TEASPOON -> "tsp"
            RecipeUnit.TABLESPOON -> "tbsp"
            RecipeUnit.NONE -> null
        }

    /** Not localized, because only the model reads it. */
    private fun format(number: Double) = number.toString().removeSuffix(".0")
}
