package io.buszi.kitchenlab.timer

import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.IBinder
import io.buszi.kitchenlab.core.model.timer.KitchenTimer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject
import kotlin.time.Duration
import kotlin.time.Instant

/**
 * Rings for as long as any timer has ended and wasn't stopped. A foreground service, because Android 17 silences sounds
 * played in the background without one. Started only by the exact alarm.
 */
class TimerRingingService : Service() {
    private val tracker: AndroidKitchenTimerTracker by inject()
    private val notifier: KitchenTimerNotifier by inject()
    private val sound by lazy { AlarmSound(this) }
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    private var shown = emptyList<KitchenTimer>()

    /** The timer whose notification keeps the service in the foreground. The others have ordinary ones. */
    private var foregroundId: Int? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        tracker.onRingingStarted()
        scope.launch { tracker.timers.collect { update() } }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        update()
        // If Android ends the app, it starts again and the timers with it.
        return START_STICKY
    }

    override fun onDestroy() {
        scope.cancel()
        sound.stop()
        tracker.onRingingStopped()
        super.onDestroy()
    }

    private fun update() {
        val ringing = tracker.ringing()
        val main = ringing.find { it.id == foregroundId } ?: ringing.firstOrNull()
        if (main == null) {
            // Android expects a notification from every service like this, even if the timer was stopped in the meantime.
            if (foregroundId == null) startInForeground(STOPPED)
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
        } else {
            for (timer in ringing - shown.toSet()) {
                notifier.cancelRunning(timer.id)
                if (timer != main) notifier.showRinging(timer)
            }
            if (main.id != foregroundId) startInForeground(main)
            sound.start()
        }
        for (timer in shown) if (ringing.none { it.id == timer.id }) notifier.cancelRinging(timer.id)
        shown = ringing
    }

    private fun startInForeground(timer: KitchenTimer) {
        foregroundId = timer.id
        startForeground(notifier.ringingId(timer.id), notifier.ringing(timer), ServiceInfo.FOREGROUND_SERVICE_TYPE_SYSTEM_EXEMPTED)
    }

    companion object {
        private val STOPPED = KitchenTimer(id = 0, plannedRecipeId = "", title = "", duration = Duration.ZERO, endsAt = Instant.DISTANT_PAST)

        fun start(context: Context) {
            context.startForegroundService(Intent(context, TimerRingingService::class.java))
        }
    }
}
