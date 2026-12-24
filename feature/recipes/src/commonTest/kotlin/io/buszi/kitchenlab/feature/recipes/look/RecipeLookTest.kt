package io.buszi.kitchenlab.feature.recipes.look

import io.buszi.kitchenlab.core.database.repository.RecipeTag
import io.buszi.kitchenlab.core.recipe.model.BuiltInTag
import kotlin.test.Test
import kotlin.test.assertEquals

class RecipeLookTest {

    @Test
    fun comesFromTheFirstTagThatHasOne() {
        val tags = listOf(BuiltInTag.DINNER, BuiltInTag.SOUP, BuiltInTag.MUSHROOMS).map { RecipeTag.BuiltIn(it) }
        assertEquals(BuiltInTag.SOUP.look, tags.look())
    }

    @Test
    fun isTheCommonOneWithoutSuchATag() {
        assertEquals(RecipeLook(), emptyList<RecipeTag>().look())
        assertEquals(RecipeLook(), listOf(RecipeTag.BuiltIn(BuiltInTag.DINNER), RecipeTag.Own("1", "Soup")).look())
    }
}
