package io.buszi.kitchenlab.feature.dough

import io.buszi.kitchenlab.core.model.session.FermentationSession
import io.buszi.kitchenlab.core.model.session.FermentationSessionTracker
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
