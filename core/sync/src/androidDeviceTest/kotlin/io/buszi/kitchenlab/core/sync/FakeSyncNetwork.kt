package io.buszi.kitchenlab.core.sync

import kotlinx.coroutines.flow.MutableStateFlow

class FakeSyncNetwork : SyncNetwork {
    val unmetered = MutableStateFlow(false)

    override fun isUnmetered() = unmetered.value

    override fun observeIsUnmetered() = unmetered
}
