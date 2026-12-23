package io.buszi.kitchenlab.feature.recipes

import io.buszi.kitchenlab.core.database.repository.RecipeTag
import io.buszi.kitchenlab.core.database.repository.TagRepository
import io.buszi.kitchenlab.core.recipe.model.BuiltInTag
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/**
 * Uses names as ids, as [FakeRecipeRepository] does.
 *
 * @param recipes needed only to change which of them have a tag.
 */
internal class FakeTagRepository(vararg ownNames: String, private val recipes: FakeRecipeRepository? = null) : TagRepository {
    val own = MutableStateFlow(ownNames.map { RecipeTag.Own(it, it) })

    override fun observeTags(): Flow<List<RecipeTag>> = own.map { own -> BuiltInTag.entries.map { RecipeTag.BuiltIn(it) } + own }

    override suspend fun addTag(name: String, builtInNames: Map<BuiltInTag, String>): RecipeTag =
        own.value.find { it.name == name } ?: RecipeTag.Own(name, name).also { own.value += it }

    override suspend fun renameTag(tagId: String, name: String, builtInNames: Map<BuiltInTag, String>): Boolean {
        own.value = own.value.map { if (it.id == tagId) it.copy(name = name) else it }
        return true
    }

    override suspend fun deleteTag(tagId: String) {
        setRecipes(tagId, emptySet())
        own.value = own.value.filterNot { it.id == tagId }
    }

    override suspend fun setRecipes(tagId: String, recipeIds: Set<String>) = recipes!!.setTag(tagId, recipeIds)
}
