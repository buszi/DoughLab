package io.buszi.kitchenlab.feature.dough

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import io.buszi.kitchenlab.feature.dough.archive.BakeArchiveScreen
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

@Serializable
data object DoughHomeRoute : NavKey

/** Finished bakes. */
@Serializable
data object BakeArchiveRoute : NavKey

/** Lets the back stack be saved and restored. Every route of this feature must be listed. */
val doughRoutes = SerializersModule {
    polymorphic(NavKey::class) {
        subclass(DoughHomeRoute::class)
        subclass(BakeArchiveRoute::class)
    }
}

/** @param onOpen receives the route of a planner, a saved plan, a bake or the archive. */
fun EntryProviderScope<NavKey>.doughEntries(onOpen: (route: NavKey) -> Unit, onBack: () -> Unit) {
    entry<DoughHomeRoute> { DoughHomeScreen(onOpen) }
    entry<BakeArchiveRoute> { BakeArchiveScreen(onOpen, onBack) }
}
