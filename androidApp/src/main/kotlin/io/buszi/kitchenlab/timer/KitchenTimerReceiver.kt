package io.buszi.kitchenlab.timer

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import kotlin.time.Duration.Companion.minutes

/** Handles timers that end, their notifications' buttons, and system events that would otherwise lose them. */
class KitchenTimerReceiver : BroadcastReceiver(), KoinComponent {
    private val tracker: AndroidKitchenTimerTracker by inject()

    override fun onReceive(context: Context, intent: Intent) {
        val timerId = intent.getIntExtra(EXTRA_TIMER_ID, 0)
        when (intent.action) {
            ACTION_TIMER_ENDED -> tracker.onAlarm { TimerRingingService.start(context) }
            ACTION_STOP -> tracker.stop(timerId)
            ACTION_ADD_MINUTE -> tracker.addTime(timerId, 1.minutes)
            else -> tracker.refresh()
        }
    }

    companion object {
        const val ACTION_TIMER_ENDED = "io.buszi.kitchenlab.action.KITCHEN_TIMER_ENDED"
        const val ACTION_STOP = "io.buszi.kitchenlab.action.STOP_KITCHEN_TIMER"
        const val ACTION_ADD_MINUTE = "io.buszi.kitchenlab.action.ADD_MINUTE"
        private const val EXTRA_TIMER_ID = "timer_id"

        fun pendingIntent(context: Context, action: String, timerId: Int = 0): PendingIntent = PendingIntent.getBroadcast(
            context,
            timerId,
            Intent(action).setClass(context, KitchenTimerReceiver::class.java)
                .addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
                .putExtra(EXTRA_TIMER_ID, timerId),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
    }
}
