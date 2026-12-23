package io.buszi.kitchenlab.feature.recipes

import io.buszi.kitchenlab.core.database.repository.RecipeTag
import io.buszi.kitchenlab.core.database.repository.TagRepository
import io.buszi.kitchenlab.core.recipe.model.BuiltInTag
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/** Uses names as ids, as [FakeRecipeRepository] does. */
internal class FakeTagRepository(vararg ownNames: String) : TagRepository {
    val own = MutableStateFlow(ownNames.map { RecipeTag.Own(it, it) })

    override fun observeTags(): Flow<List<RecipeTag>> = own.map { own -> BuiltInTag.entries.map { RecipeTag.BuiltIn(it) } + own }

    override suspend fun addTag(name: String, builtInNames: Map<BuiltInTag, String>): RecipeTag =
        own.value.find { it.name == name } ?: RecipeTag.Own(name, name).also { own.value += it }

    override suspend fun renameTag(tagId: String, name: String, builtInNames: Map<BuiltInTag, String>): Boolean = error("Not needed")
    override suspend fun deleteTag(tagId: String) = error("Not needed")
    override suspend fun setRecipes(tagId: String, recipeIds: Set<String>) = error("Not needed")
}
