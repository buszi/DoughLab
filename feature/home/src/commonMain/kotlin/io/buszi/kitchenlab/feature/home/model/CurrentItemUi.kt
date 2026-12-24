package io.buszi.kitchenlab.feature.home.model

import io.buszi.kitchenlab.core.ui.home.HomeItemUi
import io.buszi.kitchenlab.core.ui.home.HomeStepUi

/**
 * Something that is being made.
 *
 * @property step null if it has no schedule, or if its timer was started before the first step.
 * @property next null once the last step has started.
 * @property remainingMinutes until [next].
 */
data class CurrentItemUi(val item: HomeItemUi, val step: HomeStepUi?, val next: HomeStepUi?, val remainingMinutes: Int?)
