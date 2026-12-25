package io.buszi.kitchenlab.core.sync

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import org.koin.core.component.KoinComponent
import org.koin.core.component.get

/** One sync in the background. WorkManager creates it. */
internal class SyncWorker(context: Context, parameters: WorkerParameters) : CoroutineWorker(context, parameters), KoinComponent {

    override suspend fun doWork(): Result {
        val result = get<SyncManager>().sync(photosOnAnyNetwork = inputData.getBoolean(PHOTOS_ON_ANY_NETWORK, false))
        Log.i(TAG, "Synced in the background: $result")
        return when (result) {
            null, is SyncResult.Done -> Result.success()
            // Trying again helps only if the server or the way to it was gone.
            is SyncResult.Failed -> if (result.reason == SyncFailure.UNREACHABLE) Result.retry() else Result.failure()
        }
    }

    companion object {
        const val PHOTOS_ON_ANY_NETWORK = "photos_on_any_network"
        private const val TAG = "SyncWorker"
    }
}
