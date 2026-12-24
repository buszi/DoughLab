package io.buszi.kitchenlab.core.recipe.text

import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.times

/**
 * Finds times such as "20 min", "1 h 30 min" or "pół godziny" in English and Polish texts. It reads a text each time it is
 * shown, so nothing about times is saved, and they never scale.
 */
object DurationRecognizer {

    private const val SPACE = WrittenNumber.SPACE
    private const val NUMBER = "${WrittenNumber.PATTERN}(?:$SPACE(?:and${SPACE}a${SPACE}half|i${SPACE}pół))?"
    private const val BEFORE = "(?<![\\p{L}\\d.,/:])"
    private const val AFTER = "(?![\\p{L}\\d])"

    /** @property short spellings that may end with a full stop in the middle of a sentence. */
    private class TimeUnit(val duration: Duration, val short: String, val long: String) {
        val spelling = "$short|$long"
    }

    private val hour = TimeUnit(1.hours, "h|hrs?|godz", "hours?|godzin(?:a|y|ę|ie|ach|ami)?|godzinn\\p{L}+")
    private val minute = TimeUnit(1.minutes, "mins?", "minutes?|minut(?:a|y|ę|cie|ach|ami)?|minutow\\p{L}+")
    private val second = TimeUnit(1.seconds, "s|secs?|sek", "seconds?|sekund(?:a|y|ę|zie|ach|ami)?|sekundow\\p{L}+")
    private val units = listOf(hour, minute, second)

    /** "20 min", "20–25 min", "20-minutowy" or "2 hours and a half". */
    private val counted = Regex(
        "$BEFORE($NUMBER)(?:$SPACE?(?:[-–—]|to|do)$SPACE?($NUMBER))?(?:$SPACE|-)?(${units.joinToString("|") { it.spelling }})($SPACE(?:and${SPACE}a${SPACE}half|i${SPACE}pół))?$AFTER",
        RegexOption.IGNORE_CASE,
    )

    /** "1h30", with or without the minutes' unit. */
    private val compact = Regex("$BEFORE(\\d{1,2})h([0-5]\\d)(?:$SPACE?(?:m|${minute.spelling}))?$AFTER", RegexOption.IGNORE_CASE)

    /** Without a number. Those that contain another one come first. */
    private val worded = listOf(
        "three quarters of an hour|trzy kwadranse" to 45.minutes,
        "(?:a )?quarter of an hour|(?:a )?quarter[- ]hour|kwadrans" to 15.minutes,
        "(?:an|one) hour and a half|godzinę i pół|półtorej godziny|półtora godziny" to 90.minutes,
        "half an hour|(?:a )?half[- ]hour|pół godziny" to 30.minutes,
        "(?:a|one) minute and a half|półtorej minuty|półtora minuty" to 90.seconds,
        "half a minute|pół minuty" to 30.seconds,
        "(?:an|one) hour|godzinę" to 1.hours,
        "(?:a|one) minute|minutę" to 1.minutes,
    ).map { (spelling, duration) -> Regex("$BEFORE(?:${spelling.replace(" ", SPACE)})$AFTER", RegexOption.IGNORE_CASE) to duration }

    private val joining = Regex("$SPACE?(?:(?:and|i)$SPACE)?")
    private val joiningShort = Regex("\\.?$SPACE?(?:(?:and|i)$SPACE)?")
    private val ranging = Regex("$SPACE?(?:[-–—]|to|do)$SPACE?")

    /** Longer ones are a matter of the calendar and not of a timer, or a mistake. */
    private val sensible = 1.seconds..7.days

    /**
     * @property to the longer time of a range.
     * @property unit null if a smaller one can't follow, as after "1,5 h".
     * @property isShort whether a full stop after it can belong to the unit.
     */
    private class Time(val range: IntRange, val from: Duration, val to: Duration? = null, val unit: TimeUnit? = null, val isShort: Boolean = false)

    /** In the order of the [text], and never overlapping. */
    fun recognize(text: String): List<FoundDuration> {
        val joined = findAll(text).fold(emptyList<Time>()) { times, next -> times.addOrMerge(next, text, ::join) }
        val ranges = joined.fold(emptyList<Time>()) { times, next -> times.addOrMerge(next, text, ::range) }
        return ranges.filter { it.from in sensible }.map { FoundDuration(it.range, it.from) }
    }

    private fun findAll(text: String): List<Time> {
        val found = compact.findAll(text).map { match ->
            val (hours, minutes) = match.destructured
            Time(match.range, hours.toInt().hours + minutes.toInt().minutes)
        } + counted.findAll(text).mapNotNull(::readCounted) +
            worded.asSequence().flatMap { (regex, duration) -> regex.findAll(text).map { Time(it.range, duration) } }
        // The earliest, and the longest of those that start together.
        return found.sortedWith(compareBy({ it.range.first }, { -it.range.last })).fold(emptyList()) { times, next ->
            if (times.isNotEmpty() && next.range.first <= times.last().range.last) times else times + next
        }
    }

    /** Null if the numbers make no sense as a time, such as "10-8 min". */
    private fun readCounted(match: MatchResult): Time? {
        val (from, to, spelling, half) = match.destructured
        val unit = units.first { Regex(it.spelling, RegexOption.IGNORE_CASE).matches(spelling) }
        val extra = if (half.isEmpty()) 0.0 else 0.5
        val numbers = listOf(from, to).filter { it.isNotEmpty() }.map(::readNumber)
        // Such as "1/0 h".
        if (numbers.any { !it.isFinite() }) return null
        val shorter = (numbers.first() + if (to.isEmpty()) extra else 0.0) * unit.duration
        val longer = numbers.getOrNull(1)?.let { (it + extra) * unit.duration }
        if (longer != null && longer <= shorter) return null
        val isWhole = from.all { it.isDigit() } && to.isEmpty() && half.isEmpty()
        return Time(match.range, shorter, longer, unit.takeIf { isWhole }, isShort = Regex(unit.short, RegexOption.IGNORE_CASE).matches(spelling))
    }

    private fun readNumber(text: String): Double {
        val number = Regex(WrittenNumber.PATTERN).matchAt(text, 0)!!.value
        return WrittenNumber.read(number, isSmallUnit = false) + if (number.length < text.length) 0.5 else 0.0
    }

    private fun List<Time>.addOrMerge(next: Time, text: String, merge: (Time, Time, between: String) -> Time?): List<Time> {
        val last = lastOrNull() ?: return listOf(next)
        val merged = merge(last, next, text.substring(last.range.last + 1, next.range.first)) ?: return this + next
        return dropLast(1) + merged
    }

    /** "1 h" and "30 min". */
    private fun join(big: Time, small: Time, between: String): Time? {
        if (big.unit == null || small.unit == null && small.to == null) return null
        val isSmaller = (small.to ?: small.from) < big.unit.duration && (small.unit == null || small.unit.duration < big.unit.duration)
        if (!isSmaller || !(if (big.isShort) joiningShort else joining).matches(between)) return null
        return Time(big.range.first..small.range.last, big.from + small.from, small.to?.let { big.from + it }, small.unit, small.isShort)
    }

    /** "30 min" and "1 h", with a dash or a word between them. */
    private fun range(shorter: Time, longer: Time, between: String): Time? {
        if (shorter.to != null || longer.to != null || longer.from <= shorter.from || !ranging.matches(between)) return null
        return Time(shorter.range.first..longer.range.last, shorter.from, longer.from)
    }
}
