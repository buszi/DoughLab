package io.buszi.kitchenlab.feature.settings

import androidx.lifecycle.ViewModel
import io.buszi.kitchenlab.core.model.app.AppInfo
import io.buszi.kitchenlab.core.sync.SyncManager
import io.buszi.kitchenlab.core.sync.SyncState
import kotlinx.coroutines.flow.StateFlow
import org.koin.android.annotation.KoinViewModel
import org.koin.core.annotation.Provided

@KoinViewModel
internal class SettingsViewModel(syncManager: SyncManager, @Provided appInfo: AppInfo) : ViewModel() {
    val sync: StateFlow<SyncState> = syncManager.state
    val versionName: String = appInfo.versionName
}
