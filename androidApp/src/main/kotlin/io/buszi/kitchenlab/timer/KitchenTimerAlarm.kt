package io.buszi.kitchenlab.timer

import android.app.AlarmManager
import android.content.Context
import kotlin.time.Instant

/** Wakes the app when the next timer ends, also while the phone is idle. */
class KitchenTimerAlarm(context: Context) {
    private val alarmManager = context.getSystemService(AlarmManager::class.java)
    private val intent = KitchenTimerReceiver.pendingIntent(context, KitchenTimerReceiver.ACTION_TIMER_ENDED)

    /** A millisecond later, because cutting off the rest of [at] would wake the app just before the timer ends. */
    fun schedule(at: Instant) =
        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at.toEpochMilliseconds() + 1, intent)

    fun cancel() = alarmManager.cancel(intent)
}
