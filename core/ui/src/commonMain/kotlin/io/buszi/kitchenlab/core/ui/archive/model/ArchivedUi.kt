package io.buszi.kitchenlab.core.ui.archive.model

import io.buszi.kitchenlab.core.model.result.CookingResult
import kotlin.time.Instant

/** What a bake or recipe has only when it is opened from the archive. */
data class ArchivedUi(val cookedAt: Instant, val result: CookingResult, val photos: ArchivePhotosUi = ArchivePhotosUi())
