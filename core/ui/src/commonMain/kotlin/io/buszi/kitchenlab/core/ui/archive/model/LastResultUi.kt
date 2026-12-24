package io.buszi.kitchenlab.core.ui.archive.model

import io.buszi.kitchenlab.core.model.result.CookingResult
import kotlin.time.Instant

/**
 * How a plan or recipe turned out the last time it was made and given a result.
 *
 * @property id of the bake or planned recipe in the archive.
 */
data class LastResultUi(val id: String, val cookedAt: Instant, val result: CookingResult)
