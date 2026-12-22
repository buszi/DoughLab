package io.buszi.kitchenlab.feature.recipes

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import io.buszi.kitchenlab.feature.recipes.list.RecipeListScreen
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

@Serializable
data object RecipeListRoute : NavKey

/** Lets the back stack be saved and restored. Every route of this feature must be listed. */
val recipesRoutes = SerializersModule {
    polymorphic(NavKey::class) { subclass(RecipeListRoute::class) }
}

fun EntryProviderScope<NavKey>.recipesEntries() {
    entry<RecipeListRoute> { RecipeListScreen() }
}
