package io.buszi.kitchenlab.core.math.yeast

import kotlinx.serialization.Serializable

/**
 * The time from kneading to baking. The dough starts and ends at room temperature; whatever those two
 * rises leave of the total is spent in the fridge.
 *
 * @property totalHours everything, including kneading and dividing.
 * @property firstRiseHours from the start of kneading until the fridge.
 * @property finalRiseHours from leaving the fridge until baking.
 */
@Serializable
data class FermentationProfile(
    val totalHours: Double,
    val firstRiseHours: Double,
    val finalRiseHours: Double,
    val roomCelsius: Double = 24.0,
    val coldCelsius: Double = 4.0,
) {
    init {
        require(totalHours in TOTAL_HOURS) { "Total time must be in $TOTAL_HOURS h, was $totalHours" }
        require(firstRiseHours >= MIN_RISE_HOURS) { "First rise must last at least $MIN_RISE_HOURS h, was $firstRiseHours" }
        require(finalRiseHours >= MIN_RISE_HOURS) { "Final rise must last at least $MIN_RISE_HOURS h, was $finalRiseHours" }
        require(roomHours <= totalHours) { "Rises of $roomHours h don't fit in $totalHours h" }
        require(roomCelsius in ROOM_CELSIUS) { "Room temperature must be in $ROOM_CELSIUS °C, was $roomCelsius" }
        require(coldCelsius in COLD_CELSIUS) { "Fridge temperature must be in $COLD_CELSIUS °C, was $coldCelsius" }
    }

    val roomHours: Double get() = firstRiseHours + finalRiseHours
    val coldHours: Double get() = totalHours - roomHours

    companion object {
        /** Leaves room for kneading in the first rise and for dividing the dough in the final one. */
        const val MIN_RISE_HOURS = 0.5
        val TOTAL_HOURS = 2 * MIN_RISE_HOURS..120.0
        val ROOM_CELSIUS = 12.0..35.0
        val COLD_CELSIUS = 1.0..10.0
    }
}
