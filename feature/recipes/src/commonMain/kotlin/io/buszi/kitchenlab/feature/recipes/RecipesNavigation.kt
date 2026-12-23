package io.buszi.kitchenlab.feature.recipes

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import io.buszi.kitchenlab.feature.recipes.editor.RecipeEditorScreen
import io.buszi.kitchenlab.feature.recipes.list.RecipeListScreen
import io.buszi.kitchenlab.feature.recipes.recipe.RecipeScreen
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

@Serializable
data object RecipeListRoute : NavKey

@Serializable
data class RecipeRoute(val recipeId: String) : NavKey

/**
 * @property recipeId null to write a new recipe.
 * @property isFromClipboard whether a new recipe should wait for the user to paste it.
 */
@Serializable
data class RecipeEditorRoute(val recipeId: String? = null, val isFromClipboard: Boolean = false) : NavKey

/** Lets the back stack be saved and restored. Every route of this feature must be listed. */
val recipesRoutes = SerializersModule {
    polymorphic(NavKey::class) {
        subclass(RecipeListRoute::class)
        subclass(RecipeRoute::class)
        subclass(RecipeEditorRoute::class)
    }
}

fun EntryProviderScope<NavKey>.recipesEntries(onOpen: (NavKey) -> Unit, onBack: () -> Unit) {
    entry<RecipeListRoute> {
        RecipeListScreen(
            onOpen = { onOpen(RecipeRoute(it)) },
            onAdd = { isFromClipboard -> onOpen(RecipeEditorRoute(isFromClipboard = isFromClipboard)) },
        )
    }
    entry<RecipeRoute> { route -> RecipeScreen(route, onEdit = { onOpen(RecipeEditorRoute(route.recipeId)) }, onBack = onBack) }
    entry<RecipeEditorRoute> { RecipeEditorScreen(it, onClose = onBack) }
}
