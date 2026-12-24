package io.buszi.kitchenlab.core.recipe

import io.buszi.kitchenlab.core.recipe.text.DurationRecognizer.recognize
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

class DurationRecognizerTest {

    /** Each time as it is written in the [text], so that a wrong range is noticed too. */
    private fun assertFinds(text: String, vararg expected: Pair<String, Duration>) =
        assertEquals(expected.toList(), recognize(text).map { text.substring(it.range) to it.duration }, text)

    @Test
    fun readsEnglish() {
        assertFinds("Cook for 20 min.", "20 min" to 20.minutes)
        assertFinds("Cook 1 minute, stirring", "1 minute" to 1.minutes)
        assertFinds("Rest for 2 hours", "2 hours" to 2.hours)
        assertFinds("Blanch for 30 secs", "30 secs" to 30.seconds)
        assertFinds("Simmer 1.5 hrs", "1.5 hrs" to 90.minutes)
        assertFinds("Simmer 1 1/2 hours or 1½ h", "1 1/2 hours" to 90.minutes, "1½ h" to 90.minutes)
        assertFinds("After a 20-minute rest", "20-minute" to 20.minutes)
        assertFinds("Bake 45min", "45min" to 45.minutes)
    }

    @Test
    fun readsPolish() {
        assertFinds("Gotuj 20 min.", "20 min" to 20.minutes)
        assertFinds("Piecz 1,5 godziny", "1,5 godziny" to 90.minutes)
        assertFinds("Smaż 1 minutę", "1 minutę" to 1.minutes)
        assertFinds("Odstaw na 2 godz.", "2 godz" to 2.hours)
        assertFinds("Duś 5 godzin", "5 godzin" to 5.hours)
        assertFinds("Blanszuj 40 sekund lub 45 sek.", "40 sekund" to 40.seconds, "45 sek" to 45.seconds)
        assertFinds("Po 30-minutowym odpoczynku", "30-minutowym" to 30.minutes)
        assertFinds("PIECZ 10 MINUT", "10 MINUT" to 10.minutes)
    }

    @Test
    fun aRangeStartsWithTheShorterTime() {
        assertFinds("Smaż przez 8-10 min, aż", "8-10 min" to 8.minutes)
        assertFinds("Bake for 20–25 minutes", "20–25 minutes" to 20.minutes)
        assertFinds("Bake for 20 to 25 minutes", "20 to 25 minutes" to 20.minutes)
        assertFinds("Gotuj od 8 do 10 minut", "8 do 10 minut" to 8.minutes)
        assertFinds("Duś 1–1,5 godziny", "1–1,5 godziny" to 1.hours)
        assertFinds("Duś 45 min do 1 godziny", "45 min do 1 godziny" to 45.minutes)
        assertFinds("Braise for 1 h to 1 h 30 min", "1 h to 1 h 30 min" to 1.hours)
        assertFinds("Piecz 1 h 20–30 min", "1 h 20–30 min" to 80.minutes)
        assertFinds("Rest half an hour to an hour", "half an hour to an hour" to 30.minutes)
    }

    @Test
    fun joinsHoursMinutesAndSeconds() {
        assertFinds("Piecz 1 h 30 min.", "1 h 30 min" to 90.minutes)
        assertFinds("Piecz 1 godz. 15 min", "1 godz. 15 min" to 75.minutes)
        assertFinds("Piecz 1 godzinę i 20 minut", "1 godzinę i 20 minut" to 80.minutes)
        assertFinds("Bake 2 hours and 5 minutes", "2 hours and 5 minutes" to 125.minutes)
        assertFinds("Boil 6 min 30 s", "6 min 30 s" to 390.seconds)
        assertFinds("Boil 1 h 2 min 3 s", "1 h 2 min 3 s" to 3723.seconds)
        assertFinds("Bake 1h30 or 1h15min", "1h30" to 90.minutes, "1h15min" to 75.minutes)
    }

    @Test
    fun readsTimesInWords() {
        assertFinds("Odstaw na pół godziny", "pół godziny" to 30.minutes)
        assertFinds("Gotuj półtorej godziny", "półtorej godziny" to 90.minutes)
        assertFinds("Odstaw na godzinę", "godzinę" to 1.hours)
        assertFinds("Smaż minutę", "minutę" to 1.minutes)
        assertFinds("Odstaw na kwadrans", "kwadrans" to 15.minutes)
        assertFinds("Piecz 2 i pół godziny", "2 i pół godziny" to 150.minutes)
        assertFinds("Rest for half an hour", "half an hour" to 30.minutes)
        assertFinds("Rest for an hour", "an hour" to 1.hours)
        assertFinds("Bake an hour and a half", "an hour and a half" to 90.minutes)
        assertFinds("Bake 2 and a half hours", "2 and a half hours" to 150.minutes)
        assertFinds("Bake 2 hours and a half", "2 hours and a half" to 150.minutes)
        assertFinds("Rest three quarters of an hour", "three quarters of an hour" to 45.minutes)
    }

    @Test
    fun findsSeveralInOneText() {
        assertFinds("Smaż 5 min, dodaj wino i gotuj 1 h.", "5 min" to 5.minutes, "1 h" to 1.hours)
        assertFinds("Bake for 1 hour. 20 min before the end, uncover it.", "1 hour" to 1.hours, "20 min" to 20.minutes)
        // The second is shorter, so they aren't a range, and not smaller, so they aren't one time.
        assertFinds("Cook 20 min - 5 min covered", "20 min" to 20.minutes, "5 min" to 5.minutes)
        assertFinds("Fry 2 min and 3 min on the other side", "2 min" to 2.minutes, "3 min" to 3.minutes)
        assertFinds("Bake 1 h and 90 min", "1 h" to 1.hours, "90 min" to 90.minutes)
        assertFinds("Bake 1 h or 30 min", "1 h" to 1.hours, "30 min" to 30.minutes)
    }

    @Test
    fun ignoresEverythingElse() {
        val texts = listOf(
            "Heat to 180 °C", "Wlej 1,3 l bulionu", "Pokrój w kostkę 2 cm", "Garnek o średnicy min. 30 cm", "Dodaj 30% śmietanki",
            "Bake 0 min", "Bake 10-8 min", "Bake 1/0 h", "Bake 0/0 h", "Podaj o godz. 18", "Add 2 small onions", "Dodaj 3 serki", "Use 5 minced cloves", "2 handfuls",
            "Dodaj 2 minimalne porcje", "Chill for a few hours", "Odstaw na kilka godzin", "Czekaj 1000 godzin", "At 18:30 h", "",
        )
        for (text in texts) assertFinds(text)
    }
}
