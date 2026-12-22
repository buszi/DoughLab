package io.buszi.doughlab.feature.home

/** Matches texts containing every typed word, ignoring case and Polish diacritics. */
internal class SearchQuery(text: String) {
    private val words = text.normalized().split(' ').filter { it.isNotEmpty() }

    val isEmpty: Boolean get() = words.isEmpty()

    fun matches(vararg texts: String): Boolean {
        val searched = texts.joinToString(" ").normalized()
        return words.all { it in searched }
    }

    private fun String.normalized(): String = buildString(length) {
        for (char in this@normalized.lowercase()) append(PLAIN_LETTERS[char] ?: char)
    }

    private companion object {
        val PLAIN_LETTERS = "ąćęłńóśźż".zip("acelnoszz").toMap()
    }
}
