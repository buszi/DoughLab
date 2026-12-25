package io.buszi.kitchenlab.core.sync

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged
import org.koin.core.annotation.Provided
import org.koin.core.annotation.Single

/** Asks about the same as WorkManager's `UNMETERED`. A VPN such as Tailscale tells what the network below it is. */
internal class AndroidSyncNetwork(context: Context) : SyncNetwork {
    private val connectivity = context.getSystemService(ConnectivityManager::class.java)

    override fun isUnmetered(): Boolean = connectivity.getNetworkCapabilities(connectivity.activeNetwork).isUnmetered()

    override fun observeIsUnmetered(): Flow<Boolean> = callbackFlow {
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
                trySend(networkCapabilities.isUnmetered())
            }

            override fun onLost(network: Network) {
                trySend(false)
            }
        }
        // Without any network, the callback isn't called.
        send(isUnmetered())
        connectivity.registerDefaultNetworkCallback(callback)
        awaitClose { connectivity.unregisterNetworkCallback(callback) }
    }.conflate().distinctUntilChanged()

    private fun NetworkCapabilities?.isUnmetered() = this?.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED) == true
}

@Single
internal fun syncNetwork(@Provided context: Context): SyncNetwork = AndroidSyncNetwork(context.applicationContext)
