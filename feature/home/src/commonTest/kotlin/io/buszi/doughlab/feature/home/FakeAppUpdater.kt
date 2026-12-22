package io.buszi.doughlab.feature.home

import io.buszi.doughlab.core.model.update.AppUpdate
import io.buszi.doughlab.core.model.update.AppUpdater
import kotlinx.coroutines.flow.MutableStateFlow

class FakeAppUpdater : AppUpdater {
    override val availableUpdate = MutableStateFlow<AppUpdate?>(null)

    override fun install() {
        availableUpdate.value = availableUpdate.value?.copy(isDownloading = true)
    }
}
