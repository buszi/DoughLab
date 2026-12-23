package io.buszi.kitchenlab.feature.recipes

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import io.buszi.kitchenlab.feature.recipes.editor.RecipeEditorScreen
import io.buszi.kitchenlab.feature.recipes.list.RecipeListScreen
import io.buszi.kitchenlab.feature.recipes.planned.PlannedRecipeScreen
import io.buszi.kitchenlab.feature.recipes.recipe.RecipeScreen
import kotlin.uuid.Uuid
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

@Serializable
data object RecipeListRoute : NavKey

@Serializable
data class RecipeRoute(val recipeId: String) : NavKey

@Serializable
data class PlannedRecipeRoute(val plannedRecipeId: String) : NavKey

/**
 * @property recipeId null to write a new recipe.
 * @property isFromClipboard whether a new recipe should wait for the user to paste it.
 * @property openingId tells apart editors of new recipes that are open at the same time.
 */
@Serializable
data class RecipeEditorRoute(val recipeId: String? = null, val isFromClipboard: Boolean = false, val openingId: String = "") : NavKey {
    companion object {
        /** An editor that takes the text from [SharedRecipeInbox], whatever else is being edited. */
        fun forShared() = RecipeEditorRoute(isFromClipboard = true, openingId = Uuid.random().toString())
    }
}

/** Lets the back stack be saved and restored. Every route of this feature must be listed. */
val recipesRoutes = SerializersModule {
    polymorphic(NavKey::class) {
        subclass(RecipeListRoute::class)
        subclass(RecipeRoute::class)
        subclass(PlannedRecipeRoute::class)
        subclass(RecipeEditorRoute::class)
    }
}

fun EntryProviderScope<NavKey>.recipesEntries(onOpen: (NavKey) -> Unit, onBack: () -> Unit, onReplace: (NavKey) -> Unit) {
    entry<RecipeListRoute> {
        RecipeListScreen(
            onOpen = { onOpen(RecipeRoute(it)) },
            onOpenPlanned = { onOpen(PlannedRecipeRoute(it)) },
            onAdd = { isFromClipboard -> onOpen(RecipeEditorRoute(isFromClipboard = isFromClipboard)) },
        )
    }
    entry<RecipeRoute> { route ->
        RecipeScreen(
            route = route,
            onEdit = { onOpen(RecipeEditorRoute(route.recipeId)) },
            onPlanned = { onReplace(PlannedRecipeRoute(it)) },
            onBack = onBack,
        )
    }
    entry<PlannedRecipeRoute> { PlannedRecipeScreen(it, onBack = onBack) }
    entry<RecipeEditorRoute> { RecipeEditorScreen(it, onOpenShared = { onOpen(RecipeEditorRoute.forShared()) }, onClose = onBack) }
}
