package io.buszi.kitchenlab.feature.recipes.cooking

import io.buszi.kitchenlab.core.model.result.CookingResult
import kotlin.time.Duration

internal sealed interface CookingEvent {
    data class ShowStep(val index: Int) : CookingEvent

    /** For a time in the text of a step. The same one doesn't start again while it is counting down, as after a double tap. */
    data class StartFoundTimer(val title: String, val duration: Duration) : CookingEvent

    /** For a time the user has set. */
    data class StartOwnTimer(val title: String, val duration: Duration) : CookingEvent

    data class AddMinute(val timerId: Int) : CookingEvent

    data class StopTimer(val timerId: Int) : CookingEvent

    /** Archives the recipe with how it turned out. */
    data class Finish(val result: CookingResult, val photoIds: List<String> = emptyList()) : CookingEvent
}
