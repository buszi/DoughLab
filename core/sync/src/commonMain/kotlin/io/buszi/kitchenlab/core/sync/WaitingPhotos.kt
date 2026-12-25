package io.buszi.kitchenlab.core.sync

/** Photos whose files are only on one side. @property toGet those that are on the server, but not on the phone. */
internal data class WaitingPhotos(val toSend: List<String> = emptyList(), val toGet: List<String> = emptyList()) {
    val isEmpty get() = toSend.isEmpty() && toGet.isEmpty()
}
