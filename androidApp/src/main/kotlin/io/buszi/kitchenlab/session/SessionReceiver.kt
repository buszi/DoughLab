package io.buszi.kitchenlab.session

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/** Handles stage changes, the notification's buttons, and system events that would otherwise lose the timer. */
class SessionReceiver : BroadcastReceiver(), KoinComponent {
    private val tracker: AndroidFermentationSessionTracker by inject()

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            ACTION_STOP -> tracker.stop()
            ACTION_DISMISSED -> tracker.onDismissed()
            else -> {
                val result = goAsync()
                tracker.refresh(isStageChange = intent.action == ACTION_NEXT_STAGE).invokeOnCompletion { result.finish() }
            }
        }
    }

    companion object {
        const val ACTION_NEXT_STAGE = "io.buszi.kitchenlab.action.NEXT_STAGE"
        const val ACTION_STOP = "io.buszi.kitchenlab.action.STOP_TIMER"
        const val ACTION_DISMISSED = "io.buszi.kitchenlab.action.TIMER_DISMISSED"

        fun pendingIntent(context: Context, action: String): PendingIntent = PendingIntent.getBroadcast(
            context,
            0,
            Intent(action).setClass(context, SessionReceiver::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
    }
}
