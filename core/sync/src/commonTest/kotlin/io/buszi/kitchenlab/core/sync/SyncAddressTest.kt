package io.buszi.kitchenlab.core.sync

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SyncAddressTest {
    @Test
    fun completesWhatWasTyped() {
        for (typed in listOf("kitchen.example.com", " https://kitchen.example.com/ ", "https://kitchen.example.com")) {
            assertEquals(SyncAddress("https://kitchen.example.com", "key"), SyncAddress.parse(typed, " key\n"), typed)
        }
        assertEquals("https://example.com:8443/kitchen", SyncAddress.parse("example.com:8443/kitchen/", "key")?.url)
    }

    @Test
    fun refusesWhatIsNotAnHttpsAddress() {
        for (typed in listOf("", "  ", "http://example.com", "ftp://example.com", "my server", "https://", "https://me:secret@example.com", "example.com?a=b")) {
            assertNull(SyncAddress.parse(typed, "key"), typed)
        }
    }
}
