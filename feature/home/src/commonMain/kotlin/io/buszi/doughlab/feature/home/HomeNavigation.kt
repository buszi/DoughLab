package io.buszi.doughlab.feature.home

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

@Serializable
data object HomeRoute : NavKey

/** Lets the back stack be saved and restored. Every route of this feature must be listed. */
val homeRoutes = SerializersModule {
    polymorphic(NavKey::class) { subclass(HomeRoute::class) }
}

/** @param onOpenPlanner receives the planner's own navigation route. */
fun EntryProviderScope<NavKey>.homeEntries(onOpenPlanner: (route: NavKey) -> Unit) {
    entry<HomeRoute> { HomeScreen(onOpenPlanner) }
}
