package io.buszi.kitchenlab.session

import io.buszi.kitchenlab.core.model.session.FermentationSession
import io.buszi.kitchenlab.core.model.session.FermentationSessionTracker
import io.buszi.kitchenlab.core.model.time.TimeCalculator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.hours

/** Keeps the Live Update in step with the session. Only runs when a stage changes; the system does the rest. */
class AndroidFermentationSessionTracker(
    private val store: SessionStore,
    private val notifier: SessionNotifier,
    private val alarm: SessionAlarm,
    private val timeCalculator: TimeCalculator,
) : FermentationSessionTracker {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var refreshJob: Job? = null

    private val mutableActiveSession = MutableStateFlow(store.load())
    override val activeSession: StateFlow<FermentationSession?> = mutableActiveSession.asStateFlow()

    override fun start(session: FermentationSession) {
        store.save(session)
        mutableActiveSession.value = session
        refresh()
    }

    override fun stop() {
        refreshJob?.cancel()
        store.clear()
        mutableActiveSession.value = null
        alarm.cancel()
        notifier.cancelStage()
    }

    /** The timer keeps running, but its Live Update isn't forced back on the user. */
    fun onDismissed() {
        store.isPinned = false
    }

    /** Shows the current stage and schedules the next one. */
    fun refresh(isStageChange: Boolean = false): Job {
        refreshJob?.cancel()
        return scope.launch {
            val session = mutableActiveSession.value ?: return@launch
            val now = timeCalculator.now()
            val stage = session.stageAt(now)
            if (stage == null) {
                stop()
                // Old news if the phone was off at the time.
                if (now - session.endsAt < 1.hours) notifier.showBake(session)
                return@launch
            }
            alarm.schedule(stage.endsAt)
            if (store.isPinned || isStageChange) {
                notifier.showStage(session, stage, isPinned = store.isPinned, isAlert = isStageChange)
            }
        }.also { refreshJob = it }
    }
}
