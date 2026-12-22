package io.buszi.doughlab.feature.pizza

import io.buszi.doughlab.core.model.session.FermentationSession
import io.buszi.doughlab.core.model.session.FermentationSessionTracker
import kotlinx.coroutines.flow.MutableStateFlow

class FakeSessionTracker : FermentationSessionTracker {
    override val activeSession = MutableStateFlow<FermentationSession?>(null)

    override fun start(session: FermentationSession) {
        activeSession.value = session
    }

    override fun stop() {
        activeSession.value = null
    }
}
