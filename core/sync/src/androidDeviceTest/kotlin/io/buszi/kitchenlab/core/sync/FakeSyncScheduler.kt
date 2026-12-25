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

    override fun cancel() {
        isDaily = false
    }
}
