package io.buszi.kitchenlab.core.model.session

import kotlin.time.Instant

/**
 * What is happening right now.
 *
 * @property step null while waiting for the first step to start.
 */
data class SessionStage(val step: SessionStep?, val endsAt: Instant)
