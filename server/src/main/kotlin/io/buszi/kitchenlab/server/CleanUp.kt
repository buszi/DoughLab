package io.buszi.kitchenlab.server

import io.buszi.kitchenlab.server.document.DocumentStore
import io.buszi.kitchenlab.server.photo.PhotoStore
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days

/** Forgets old versions, deleted items and their photos after [KEPT_FOR]. */
class CleanUp(
    private val documents: DocumentStore,
    private val photos: PhotoStore,
    private val spaces: Set<String>,
    private val clock: Clock,
) {
    /** @return how many versions and photos were removed. */
    suspend fun run(): Pair<Int, Int> {
        val oldest = clock.now() - KEPT_FOR
        val versions = documents.deleteHistoryBefore(oldest)
        val files = spaces.sumOf { photos.deleteExcept(it, documents.photoIdsToKeep(it, oldest), oldest) }
        return versions to files
    }

    companion object {
        val KEPT_FOR = 90.days
    }
}
