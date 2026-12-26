package io.buszi.kitchenlab.feature.settings.sync

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.buszi.kitchenlab.core.model.time.TimeCalculator
import io.buszi.kitchenlab.core.sync.SyncAddress
import io.buszi.kitchenlab.core.sync.SyncManager
import io.buszi.kitchenlab.core.sync.SyncState
import io.buszi.kitchenlab.core.sync.Waiting
import io.buszi.kitchenlab.feature.settings.sync.model.SyncUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.koin.android.annotation.KoinViewModel

@KoinViewModel
internal class SyncViewModel(private val syncManager: SyncManager, private val timeCalculator: TimeCalculator) : ViewModel() {

    private val mutableConnecting = MutableStateFlow(SyncUiState.Disconnected())

    val uiState: StateFlow<SyncUiState> = combine(
        syncManager.state,
        mutableConnecting,
        syncManager.observeWaiting().onStart { emit(Waiting()) },
    ) { sync, connecting, waiting ->
        if (sync.serverUrl == null) connecting else connected(sync, waiting)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), initialState())

    fun onEvent(event: SyncEvent) {
        when (event) {
            is SyncEvent.Connect -> connect(event)
            SyncEvent.SyncNow -> viewModelScope.launch { syncManager.sync() }
            SyncEvent.SyncPhotosNow -> viewModelScope.launch { syncManager.syncPhotosNow() }
            SyncEvent.Disconnect -> {
                mutableConnecting.value = SyncUiState.Disconnected()
                syncManager.disconnect()
            }
        }
    }

    private fun connect(event: SyncEvent.Connect) {
        if (mutableConnecting.value.isConnecting) return
        val address = SyncAddress.parse(event.url, event.key)
        if (address == null) {
            mutableConnecting.value = SyncUiState.Disconnected(isAddressInvalid = true)
            return
        }
        mutableConnecting.value = SyncUiState.Disconnected(isConnecting = true)
        viewModelScope.launch {
            mutableConnecting.value = SyncUiState.Disconnected(failure = syncManager.connect(address))
            syncManager.sync()
        }
    }

    private fun initialState(): SyncUiState =
        syncManager.state.value.let { if (it.serverUrl == null) SyncUiState.Disconnected() else connected(it) }

    private fun connected(sync: SyncState, waiting: Waiting = Waiting()) = SyncUiState.Connected(sync, waiting, sync.isCopyOverdue(timeCalculator))
}
