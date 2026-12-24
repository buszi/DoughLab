package io.buszi.kitchenlab.timer

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.Ringtone
import android.media.RingtoneManager
import android.os.PowerManager
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.VibratorManager
import kotlin.time.Duration.Companion.hours

/** The user's alarm sound at the volume of alarms, over and over, with vibration. */
class AlarmSound(private val context: Context) {
    private val audioManager = context.getSystemService(AudioManager::class.java)
    private val vibrator = context.getSystemService(VibratorManager::class.java).defaultVibrator
    private val attributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_ALARM)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
        .build()

    /** Pauses music until the timer is stopped. */
    private val focus = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
        .setAudioAttributes(attributes)
        .setOnAudioFocusChangeListener {}
        .build()

    /** Keeps a locked phone awake between two repetitions. */
    private val wakeLock = context.getSystemService(PowerManager::class.java)
        .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "KitchenLab:timer")
        .apply { setReferenceCounted(false) }

    private var isPlaying = false
    private var ringtone: Ringtone? = null

    fun start() {
        if (isPlaying) return
        isPlaying = true
        wakeLock.acquire(1.hours.inWholeMilliseconds)
        audioManager.requestAudioFocus(focus)
        // Null if the user has set alarms to be silent. It still vibrates then.
        val uri = RingtoneManager.getActualDefaultRingtoneUri(context, RingtoneManager.TYPE_ALARM)
        ringtone = uri?.let { RingtoneManager.getRingtone(context, it) }?.apply {
            audioAttributes = attributes
            isLooping = true
            play()
        }
        vibrator.vibrate(
            VibrationEffect.createWaveform(longArrayOf(0, 500, 500), 0),
            VibrationAttributes.createForUsage(VibrationAttributes.USAGE_ALARM),
        )
    }

    fun stop() {
        if (!isPlaying) return
        isPlaying = false
        ringtone?.stop()
        ringtone = null
        vibrator.cancel()
        audioManager.abandonAudioFocusRequest(focus)
        wakeLock.release()
    }
}
