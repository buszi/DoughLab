package io.buszi.kitchenlab

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.lifecycleScope
import io.buszi.kitchenlab.core.database.repository.PhotoRepository
import io.buszi.kitchenlab.core.database.trash.TrashRepository
import io.buszi.kitchenlab.core.model.photo.PhotoFiles
import io.buszi.kitchenlab.core.sync.SyncManager
import io.buszi.kitchenlab.core.ui.photo.LocalPhotoFiles
import io.buszi.kitchenlab.core.ui.testing.exposeTestTags
import io.buszi.kitchenlab.core.ui.theme.KitchenLabTheme
import io.buszi.kitchenlab.navigation.AppNavigation
import io.buszi.kitchenlab.navigation.OpenRequest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

/**
 * @param openRequests screens to open, each emitted once.
 * @param sharedTexts recipes shared from other apps, each emitted once.
 */
@Composable
fun App(openRequests: Flow<OpenRequest>, sharedTexts: Flow<String>) {
    val photos = koinInject<PhotoRepository>()
    val trash = koinInject<TrashRepository>()
    LaunchedEffect(photos, trash) {
        trash.cleanUp()
        photos.cleanUp()
    }
    val syncManager = koinInject<SyncManager>()
    LaunchedEffect(syncManager) { syncManager.syncAfterChanges() }
    // Each time the app is opened, also if it was still in the background.
    LifecycleStartEffect(syncManager) {
        val sync = lifecycleScope.launch { syncManager.sync() }
        onStopOrDispose { sync.cancel() }
    }
    CompositionLocalProvider(LocalPhotoFiles provides koinInject<PhotoFiles>()) {
        KitchenLabTheme {
            Surface(Modifier.fillMaxSize().exposeTestTags()) {
                AppNavigation(openRequests, sharedTexts)
            }
        }
    }
}
