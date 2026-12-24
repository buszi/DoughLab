package io.buszi.kitchenlab.core.ui.archive.model

import io.buszi.kitchenlab.core.model.result.CookingResult
import kotlin.time.Instant

/**
 * A finished bake or recipe on the list.
 *
 * @property summary a line about its size or settings, or empty.
 * @property canOpen false if nothing in this version of the app can show it.
 */
data class ArchiveItemUi(
    val id: String,
    val title: String,
    val summary: String,
    val cookedAt: Instant,
    val result: CookingResult,
    val canOpen: Boolean = true,
)
