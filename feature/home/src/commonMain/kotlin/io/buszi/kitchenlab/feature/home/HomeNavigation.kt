package io.buszi.kitchenlab.feature.home

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import io.buszi.kitchenlab.feature.home.shopping.ShoppingScreen
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

/** What is being made and planned in the whole app. */
@Serializable
data object HomeRoute : NavKey

/** What to buy for all of it. */
@Serializable
data object ShoppingRoute : NavKey

/** Lets the back stack be saved and restored. Every route of this feature must be listed. */
val homeRoutes = SerializersModule {
    polymorphic(NavKey::class) {
        subclass(HomeRoute::class)
        subclass(ShoppingRoute::class)
    }
}

/** @param onOpen receives the route of a bake, a planned recipe or the shopping list. */
fun EntryProviderScope<NavKey>.homeEntries(
    onOpen: (route: NavKey) -> Unit,
    onOpenDough: () -> Unit,
    onOpenRecipes: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenSync: () -> Unit,
    onBack: () -> Unit,
) {
    entry<HomeRoute> { HomeScreen(onOpen, onOpenDough, onOpenRecipes, onOpenSettings, onOpenSync) }
    entry<ShoppingRoute> { ShoppingScreen(onBack) }
}
