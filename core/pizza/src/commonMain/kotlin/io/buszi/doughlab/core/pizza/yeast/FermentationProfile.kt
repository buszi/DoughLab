package io.buszi.doughlab.core.pizza.yeast

/** Total time from adding the yeast to baking, split into room-temperature and fridge hours. */
data class FermentationProfile(
    val roomHours: Double,
    val roomCelsius: Double,
    val coldHours: Double,
    val coldCelsius: Double,
) {
    init {
        require(roomHours in ROOM_HOURS) { "Room temperature hours must be in $ROOM_HOURS, was $roomHours" }
        require(roomCelsius in ROOM_CELSIUS) { "Room temperature must be in $ROOM_CELSIUS °C, was $roomCelsius" }
        require(coldHours in COLD_HOURS) { "Cold hours must be in $COLD_HOURS, was $coldHours" }
        require(coldCelsius in COLD_CELSIUS) { "Fridge temperature must be in $COLD_CELSIUS °C, was $coldCelsius" }
        require(roomHours + coldHours >= 1.0) { "Fermentation must last at least 1 hour" }
    }

    companion object {
        val ROOM_HOURS = 0.0..48.0
        val ROOM_CELSIUS = 12.0..35.0
        val COLD_HOURS = 0.0..120.0
        val COLD_CELSIUS = 1.0..10.0
    }
}
