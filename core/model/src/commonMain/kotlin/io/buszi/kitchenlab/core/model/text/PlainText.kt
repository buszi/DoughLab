package io.buszi.kitchenlab.core.model.text

private val PLAIN_LETTERS = "ąćęłńóśźż".zip("acelnoszz").toMap()

/** For comparing texts typed by the user. "Żurek" becomes "zurek". */
fun String.withoutCaseAndDiacritics(): String = buildString(length) {
    for (char in this@withoutCaseAndDiacritics.lowercase()) append(PLAIN_LETTERS[char] ?: char)
}
