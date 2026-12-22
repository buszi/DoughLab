package io.buszi.kitchenlab.session

import android.app.AlarmManager
import android.content.Context
import kotlin.time.Instant

/** Wakes the app when the next stage starts, also while the phone is idle. */
class SessionAlarm(context: Context) {
    private val alarmManager = context.getSystemService(AlarmManager::class.java)
    private val intent = SessionReceiver.pendingIntent(context, SessionReceiver.ACTION_NEXT_STAGE)

    fun schedule(at: Instant) =
        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at.toEpochMilliseconds(), intent)

    fun cancel() = alarmManager.cancel(intent)
}
