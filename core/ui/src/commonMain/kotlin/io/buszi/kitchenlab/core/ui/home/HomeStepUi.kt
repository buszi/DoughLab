package io.buszi.kitchenlab.core.ui.home

import androidx.compose.runtime.Immutable
import kotlin.time.Instant

/** A step of a [HomeItemUi], which lasts until the next one starts. */
@Immutable
data class HomeStepUi(val title: String, val startAt: Instant, val temperatureCelsius: Double? = null)
