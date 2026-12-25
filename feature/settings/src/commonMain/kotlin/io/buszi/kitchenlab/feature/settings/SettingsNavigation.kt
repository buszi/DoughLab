package io.buszi.kitchenlab.feature.settings

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import io.buszi.kitchenlab.feature.settings.sync.SyncScreen
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

@Serializable
data object SettingsRoute : NavKey

/** The user's own server. */
@Serializable
data object SyncRoute : NavKey

/** Lets the back stack be saved and restored. Every route of this feature must be listed. */
val settingsRoutes = SerializersModule {
    polymorphic(NavKey::class) {
        subclass(SettingsRoute::class)
        subclass(SyncRoute::class)
    }
}

fun EntryProviderScope<NavKey>.settingsEntries(onOpen: (route: NavKey) -> Unit, onBack: () -> Unit) {
    entry<SettingsRoute> { SettingsScreen(onOpen, onBack) }
    entry<SyncRoute> { SyncScreen(onBack) }
}
