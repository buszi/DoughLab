package io.buszi.kitchenlab.core.sync

class FakeSyncScheduler : SyncScheduler {
    var soonCount = 0
    var isDaily = false

    override fun syncSoon() {
        soonCount++
    }

    override fun syncDaily() {
        isDaily = true
    }

    /** For each call, whether on any network. */
    val photoSyncs = mutableListOf<Boolean>()

    override fun syncPhotos(onAnyNetwork: Boolean) {
        photoSyncs += onAnyNetwork
    }

    override fun cancel() {
        isDaily = false
    }
}
