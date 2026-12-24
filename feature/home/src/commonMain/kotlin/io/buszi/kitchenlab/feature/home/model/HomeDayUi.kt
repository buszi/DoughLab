package io.buszi.kitchenlab.feature.home.model

import io.buszi.kitchenlab.core.ui.home.HomeItemUi
import kotlin.time.Instant

/**
 * @property date any time on that day.
 * @property items those that start on that day, the first one first.
 */
data class HomeDayUi(val day: RelativeDay, val date: Instant, val items: List<HomeItemUi>)
