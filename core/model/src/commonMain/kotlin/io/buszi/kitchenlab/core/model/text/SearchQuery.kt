package io.buszi.kitchenlab.core.model.text

/** Matches texts containing every typed word, ignoring case and Polish diacritics. */
class SearchQuery(text: String) {
    private val words = text.withoutCaseAndDiacritics().split(' ').filter { it.isNotEmpty() }

    val isEmpty: Boolean get() = words.isEmpty()

    fun matches(vararg texts: String): Boolean {
        val searched = texts.joinToString(" ").withoutCaseAndDiacritics()
        return words.all { it in searched }
    }
}
