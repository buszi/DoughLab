package io.buszi.kitchenlab.session

import android.app.Notification
import android.app.Notification.Metric
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.graphics.drawable.Icon
import io.buszi.kitchenlab.MainActivity
import io.buszi.kitchenlab.R
import io.buszi.kitchenlab.core.model.planner.PlannerCategory
import io.buszi.kitchenlab.core.model.planner.PlannerRegistry
import io.buszi.kitchenlab.core.model.session.FermentationSession
import io.buszi.kitchenlab.core.model.session.SessionStage
import kotlin.time.toJavaInstant

/** Shows the session as an Android 17 Live Update. The system counts the remaining time down by itself. */
class SessionNotifier(private val context: Context, private val plannerRegistry: PlannerRegistry) {
    private val manager = context.getSystemService(NotificationManager::class.java)

    /**
     * @param isPinned shows a Live Update; otherwise an ordinary notification that can be swiped away.
     * @param isAlert makes a sound, for when there is something to do.
     */
    suspend fun showStage(session: FermentationSession, stage: SessionStage, isPinned: Boolean, isAlert: Boolean) {
        val planner = plannerRegistry.planners.find { it.id == session.plannerId }
        val titleKey = stage.step?.titleKey
        val stageTitle = when (titleKey) {
            null -> context.getString(R.string.stage_before_start)
            else -> planner?.stepTitle(titleKey) ?: titleKey
        }
        // Each metric gets a third of the width, so the full name goes in the title.
        val stageShortTitle = when (titleKey) {
            null -> context.getString(R.string.stage_before_start_short)
            else -> planner?.stepShortTitle(titleKey) ?: titleKey
        }
        val temperature = stage.step?.temperatureCelsius?.let { Metric.FixedFloat(it.toFloat(), "°C", 0, 1) }
            ?: Metric.FixedText(context.getString(R.string.metric_no_temperature))
        val remaining = Metric.TimeDifference.forTimer(stage.endsAt.toJavaInstant(), Metric.TimeDifference.FORMAT_ADAPTIVE)

        val builder = builder(session)
            .setContentTitle("$stageTitle · ${session.planTitle}")
            .setStyle(
                Notification.MetricStyle()
                    .addMetric(Metric(Metric.FixedText(stageShortTitle), context.getString(R.string.metric_stage)))
                    .addMetric(Metric(remaining, context.getString(R.string.metric_remaining), Notification.SEMANTIC_STYLE_SAFE))
                    .addMetric(Metric(temperature, context.getString(R.string.metric_temperature)))
                    .setCriticalMetric(1),
            )
            .setCategory(Notification.CATEGORY_STOPWATCH)
            .setOngoing(isPinned)
            .setRequestPromotedOngoing(isPinned)
            .setDeleteIntent(SessionReceiver.pendingIntent(context, SessionReceiver.ACTION_DISMISSED))
            .addAction(stopAction())
        if (!isAlert) {
            // A group whose missing summary is the one to make a sound: the platform's way to stay silent.
            builder.setGroup(SILENT_GROUP).setGroupAlertBehavior(Notification.GROUP_ALERT_SUMMARY)
        }
        manager.notify(STAGE_ID, builder.build())
    }

    /** Baking ends the session, so this is an ordinary notification. */
    fun showBake(session: FermentationSession) {
        val notification = builder(session)
            .setContentTitle(context.getString(R.string.time_to_bake))
            .setContentText(session.planTitle)
            .setAutoCancel(true)
            .build()
        manager.notify(BAKE_ID, notification)
    }

    fun cancelStage() = manager.cancel(STAGE_ID)

    private fun builder(session: FermentationSession): Notification.Builder {
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, context.getString(R.string.timer_channel), NotificationManager.IMPORTANCE_DEFAULT),
        )
        return Notification.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setColor(context.getColor(colorOf(session)))
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .setShowWhen(false)
            .setContentIntent(openPlan(session))
    }

    private fun colorOf(session: FermentationSession): Int =
        when (plannerRegistry.planners.find { it.id == session.plannerId }?.category) {
            PlannerCategory.PIZZA -> R.color.category_pizza
            PlannerCategory.FOCACCIA -> R.color.category_focaccia
            else -> R.color.category_other
        }

    private fun openPlan(session: FermentationSession): PendingIntent = PendingIntent.getActivity(
        context,
        0,
        MainActivity.openPlanIntent(context, session.plannerId, session.planId),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )

    private fun stopAction(): Notification.Action = Notification.Action.Builder(
        Icon.createWithResource(context, R.drawable.ic_stop),
        context.getString(R.string.stop_timer),
        SessionReceiver.pendingIntent(context, SessionReceiver.ACTION_STOP),
    ).build()

    private companion object {
        const val CHANNEL_ID = "fermentation_timer"
        const val SILENT_GROUP = "silent"
        const val STAGE_ID = 1
        const val BAKE_ID = 2
    }
}
