package io.buszi.kitchenlab.core.recipe.model

import kotlinx.serialization.Serializable

/**
 * A dish written from start to end.
 *
 * @property servings a whole number as written by the user, but any after scaling.
 * @property mainIngredientId the ingredient whose amount sets the size of the recipe, such as 500 g of pasta.
 * It must have a single number as its amount. Null if the recipe can be scaled only by servings.
 * @property description a sentence that says what the dish is, or blank.
 */
@Serializable
data class Recipe(
    val title: String,
    val servings: Double,
    val ingredientSections: List<IngredientSection> = emptyList(),
    val stepSections: List<StepSection> = emptyList(),
    val mainIngredientId: String? = null,
    val description: String = "",
) {
    val ingredients: List<RecipeIngredient> get() = ingredientSections.flatMap { it.ingredients }

    /** The amount of the main ingredient, or null if there is none. */
    val mainAmount: Quantity.Amount?
        get() = ingredients.find { it.id == mainIngredientId }?.quantity as? Quantity.Amount

    init {
        require(servings > 0 && servings.isFinite()) { "Servings must be above 0, were $servings" }
        val ids = ingredients.map { it.id }
        require(ids.size == ids.toSet().size) { "Ingredient ids must be unique" }
        require(mainIngredientId == null || mainAmount.let { it != null && it.to == null }) {
            "The main ingredient must be in the recipe and have a single number as its amount"
        }
    }

    /** What to pass to [scaled] to use [amount] of the main ingredient, in the unit it is saved in. */
    fun factorForMainAmount(amount: Double): Double {
        val main = requireNotNull(mainAmount) { "The recipe has no main ingredient" }
        return amount / main.from
    }

    /** What to pass to [scaled] to make [servings]. */
    fun factorForServings(servings: Double): Double = servings / this.servings

    /** A copy for reading, not for saving, since scaled amounts in texts no longer have the user's spelling. */
    fun scaled(factor: Double): Recipe {
        require(factor > 0 && factor.isFinite()) { "The factor must be above 0, was $factor" }
        if (factor == 1.0) return this
        return copy(
            servings = servings * factor,
            ingredientSections = ingredientSections.map { section ->
                section.copy(ingredients = section.ingredients.map { it.scaled(factor) })
            },
            stepSections = stepSections.map { section ->
                section.copy(steps = section.steps.map { it.copy(text = it.text.scaled(factor)) })
            },
        )
    }

    private fun RecipeIngredient.scaled(factor: Double) = copy(
        quantity = when (quantity) {
            is Quantity.Amount -> quantity.scaled(factor)
            is Quantity.TextOnly -> quantity
        },
        note = note.scaled(factor),
    )
}
