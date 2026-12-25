package io.buszi.kitchenlab.feature.recipes

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import io.buszi.kitchenlab.feature.recipes.archive.RecipeArchiveScreen
import io.buszi.kitchenlab.feature.recipes.cooking.CookingScreen
import io.buszi.kitchenlab.feature.recipes.editor.RecipeEditorScreen
import io.buszi.kitchenlab.feature.recipes.list.RecipeListScreen
import io.buszi.kitchenlab.feature.recipes.planned.PlannedRecipeScreen
import io.buszi.kitchenlab.feature.recipes.recipe.RecipeScreen
import io.buszi.kitchenlab.feature.recipes.tags.TagListScreen
import io.buszi.kitchenlab.feature.recipes.tags.TagScreen
import kotlin.uuid.Uuid
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

@Serializable
data object RecipeListRoute : NavKey

@Serializable
data class RecipeRoute(val recipeId: String) : NavKey

/** Finished planned recipes. */
@Serializable
data object RecipeArchiveRoute : NavKey

/** A planned recipe, or a finished one. */
@Serializable
data class PlannedRecipeRoute(val plannedRecipeId: String) : NavKey

/** The steps of a planned recipe one by one. Opened only from its [PlannedRecipeRoute]. */
@Serializable
data class CookingRoute(val plannedRecipeId: String) : NavKey

/**
 * @property recipeId null to write a new recipe.
 * @property isFromClipboard whether to wait for the user to paste the recipe. A saved one is changed in a chat with Gemini first.
 * @property openingId tells apart editors of new recipes that are open at the same time.
 */
@Serializable
data class RecipeEditorRoute(val recipeId: String? = null, val isFromClipboard: Boolean = false, val openingId: String = "") : NavKey {
    companion object {
        /** An editor that takes the text from [SharedRecipeInbox], whatever else is being edited. */
        fun forShared() = RecipeEditorRoute(isFromClipboard = true, openingId = Uuid.random().toString())
    }
}

@Serializable
data object TagListRoute : NavKey

/** @property isNew whether the user has just added the tag, so its recipes are checked at once. */
@Serializable
data class TagRoute(val tagId: String, val isNew: Boolean = false) : NavKey

/** Lets the back stack be saved and restored. Every route of this feature must be listed. */
val recipesRoutes = SerializersModule {
    polymorphic(NavKey::class) {
        subclass(RecipeListRoute::class)
        subclass(RecipeRoute::class)
        subclass(RecipeArchiveRoute::class)
        subclass(PlannedRecipeRoute::class)
        subclass(CookingRoute::class)
        subclass(RecipeEditorRoute::class)
        subclass(TagListRoute::class)
        subclass(TagRoute::class)
    }
}

fun EntryProviderScope<NavKey>.recipesEntries(onOpen: (NavKey) -> Unit, onBack: () -> Unit, onReplace: (NavKey) -> Unit) {
    entry<RecipeListRoute> {
        RecipeListScreen(
            onOpen = { onOpen(RecipeRoute(it)) },
            onOpenPlanned = { onOpen(PlannedRecipeRoute(it)) },
            onAdd = { isFromClipboard -> onOpen(RecipeEditorRoute(isFromClipboard = isFromClipboard)) },
            onManageTags = { onOpen(TagListRoute) },
            onOpenArchive = { onOpen(RecipeArchiveRoute) },
        )
    }
    entry<RecipeRoute> { route ->
        RecipeScreen(
            route = route,
            onEdit = { onOpen(RecipeEditorRoute(route.recipeId)) },
            onChangeWithGemini = { onOpen(RecipeEditorRoute(route.recipeId, isFromClipboard = true)) },
            onPlanned = { onReplace(PlannedRecipeRoute(it)) },
            onOpenArchived = { onOpen(PlannedRecipeRoute(it)) },
            onBack = onBack,
        )
    }
    entry<TagListRoute> { TagListScreen(onOpen = { onOpen(TagRoute(it)) }, onOpenNew = { onOpen(TagRoute(it, isNew = true)) }, onBack = onBack) }
    entry<TagRoute> { TagScreen(it, onBack = onBack) }
    entry<RecipeArchiveRoute> { RecipeArchiveScreen(onOpen = { onOpen(PlannedRecipeRoute(it)) }, onBack = onBack) }
    entry<PlannedRecipeRoute> { route ->
        PlannedRecipeScreen(
            route = route,
            onOpenArchived = { onOpen(PlannedRecipeRoute(it)) },
            onOpenRecipe = { onOpen(RecipeRoute(it)) },
            onPlannedAgain = { onReplace(PlannedRecipeRoute(it)) },
            onCook = { onOpen(CookingRoute(route.plannedRecipeId)) },
            onBack = onBack,
        )
    }
    entry<CookingRoute> {
        CookingScreen(
            route = it,
            // The planned recipe below would only close too.
            onFinished = {
                onBack()
                onBack()
            },
            onBack = onBack,
        )
    }
    entry<RecipeEditorRoute> { RecipeEditorScreen(it, onOpenShared = { onOpen(RecipeEditorRoute.forShared()) }, onClose = onBack) }
}
