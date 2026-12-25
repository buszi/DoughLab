package io.buszi.kitchenlab.feature.recipes.overview

import io.buszi.kitchenlab.core.database.repository.PhotoRepository
import io.buszi.kitchenlab.core.database.repository.PlannedRecipe
import io.buszi.kitchenlab.core.database.repository.PlannedRecipeRepository
import io.buszi.kitchenlab.core.database.repository.RecipeRepository
import io.buszi.kitchenlab.core.ui.home.HomeIngredientUi
import io.buszi.kitchenlab.core.ui.home.HomeItemSource
import io.buszi.kitchenlab.core.ui.home.HomeItemUi
import io.buszi.kitchenlab.core.ui.home.HomeShoppingUi
import io.buszi.kitchenlab.feature.recipes.PlannedRecipeRoute
import io.buszi.kitchenlab.feature.recipes.look.look
import io.buszi.kitchenlab.feature.recipes.scaling.inSize
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import org.koin.core.annotation.Single

/** Planned recipes. They have no schedule, only the time to eat. */
@Single(binds = [HomeItemSource::class])
internal class PlannedRecipeHomeItemSource(
    private val plannedRecipeRepository: PlannedRecipeRepository,
    private val recipeRepository: RecipeRepository,
    private val photoRepository: PhotoRepository,
) : HomeItemSource {

    override fun observeItems(): Flow<List<HomeItemUi>> = observeWithLooks { planned, look, photoPath ->
        HomeItemUi(
            id = planned.id,
            title = planned.title,
            summary = "",
            at = planned.plannedFor,
            steps = emptyList(),
            checkedCount = planned.checkedIngredientIds.size,
            ingredientCount = planned.recipe?.ingredients.orEmpty().size,
            route = PlannedRecipeRoute(planned.id),
            look = look,
            photoPath = photoPath,
        )
    }

    override fun observeShopping(): Flow<List<HomeShoppingUi>> = observeWithLooks { planned, look, photoPath ->
        planned.recipe?.inSize(planned.size)?.let { scaled ->
            HomeShoppingUi(
                itemId = planned.id,
                title = planned.title,
                at = planned.plannedFor,
                look = look,
                ingredients = scaled.recipe.ingredients.map {
                    HomeIngredientUi(it.id, it.name, isChecked = it.id in planned.checkedIngredientIds, RecipeIngredientTexts(scaled, it))
                },
                photoPath = photoPath,
            )
        }
    }

    override suspend fun setIngredientChecked(itemId: String, ingredientId: String, isChecked: Boolean) =
        plannedRecipeRepository.setIngredientChecked(itemId, ingredientId, isChecked)

    /** Tags and the picture belong to the recipe and not to its copy. */
    private fun <T : Any> observeWithLooks(transform: (planned: PlannedRecipe, look: PlannedRecipeLook, photoPath: String?) -> T?): Flow<List<T>> = combine(
        plannedRecipeRepository.observePlannedRecipes(),
        recipeRepository.observeRecipes(),
        photoRepository.observeRecipePictures(),
    ) { planned, recipes, pictures ->
        val tags = recipes.associate { it.id to it.tags }
        planned.mapNotNull { transform(it, PlannedRecipeLook(tags[it.recipeId].orEmpty().look()), pictures.ofSources[it.recipeId]) }
    }
}
