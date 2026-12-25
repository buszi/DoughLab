package io.buszi.kitchenlab.core.sync

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import java.util.concurrent.TimeUnit
import org.koin.core.annotation.Provided
import org.koin.core.annotation.Single

internal class WorkManagerSyncScheduler(private val context: Context) : SyncScheduler {
    /** Only when it is needed, because WorkManager starts up on its own first. */
    private val workManager get() = WorkManager.getInstance(context)
    private val needsNetwork = Constraints(requiredNetworkType = NetworkType.CONNECTED)

    override fun syncSoon() {
        val request = OneTimeWorkRequestBuilder<SyncWorker>()
            .setInitialDelay(5, TimeUnit.SECONDS)
            .setConstraints(needsNetwork)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 1, TimeUnit.MINUTES)
            .build()
        // Replacing one that is running only interrupts it, and the new one goes on.
        workManager.enqueueUniqueWork(SOON, ExistingWorkPolicy.REPLACE, request)
    }

    override fun syncDaily() {
        val request = PeriodicWorkRequestBuilder<SyncWorker>(1, TimeUnit.DAYS)
            .setInitialDelay(1, TimeUnit.DAYS)
            .setConstraints(needsNetwork)
            .build()
        workManager.enqueueUniquePeriodicWork(DAILY, ExistingPeriodicWorkPolicy.KEEP, request)
    }

    override fun syncPhotos(onAnyNetwork: Boolean) {
        val request = OneTimeWorkRequestBuilder<SyncWorker>()
            .setInputData(workDataOf(SyncWorker.PHOTOS_ON_ANY_NETWORK to onAnyNetwork))
            .setConstraints(if (onAnyNetwork) needsNetwork else Constraints(requiredNetworkType = NetworkType.UNMETERED))
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 1, TimeUnit.MINUTES)
            .build()
        // What the user has asked for takes the place of one that waits for Wi-Fi, but not the other way round.
        workManager.enqueueUniqueWork(PHOTOS, if (onAnyNetwork) ExistingWorkPolicy.REPLACE else ExistingWorkPolicy.KEEP, request)
    }

    override fun cancel() {
        workManager.cancelUniqueWork(PHOTOS)
        workManager.cancelUniqueWork(SOON)
        workManager.cancelUniqueWork(DAILY)
    }

    private companion object {
        const val SOON = "sync_soon"
        const val PHOTOS = "sync_photos"
        const val DAILY = "sync_daily"
    }
}

@Single
internal fun syncScheduler(@Provided context: Context): SyncScheduler = WorkManagerSyncScheduler(context.applicationContext)
