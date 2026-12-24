package io.buszi.kitchenlab.core.ui.component

/** A separator of thousands: it stands between digits, with exactly three after it. */
private val thousands = Regex("""(?<=\d)[\s\u00A0\u202F.,](?=\d{3}(?!\d))""")
private val number = Regex("""\d+""")

/** Whether the numbers in [new] are larger than in [old], such as `1,040 g` after `980 g`, or `10` after `9.8`. */
internal fun isRollingUp(old: String, new: String): Boolean {
    val from = numbersIn(old)
    val to = numbersIn(new)
    val differing = from.zip(to).firstOrNull { (a, b) -> a != b } ?: return to.size >= from.size
    return differing.second > differing.first
}

private fun numbersIn(text: String): List<Long> =
    number.findAll(text.replace(thousands, "")).mapNotNull { it.value.toLongOrNull() }.toList()

/**
 * For each character of [new], the index of the one in [old] it takes the place of, or null if there is none. They are
 * paired from the end, so that the unit stays and a number grows to the left.
 */
internal fun replacedIndices(old: String, new: String): List<Int?> =
    new.indices.map { index -> (index + old.length - new.length).takeIf { it in old.indices } }
