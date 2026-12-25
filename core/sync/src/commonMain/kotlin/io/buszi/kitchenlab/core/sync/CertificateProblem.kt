package io.buszi.kitchenlab.core.sync

/** Whether a call failed because the server's certificate isn't valid. */
internal expect fun Throwable.isCertificateProblem(): Boolean
