package io.buszi.kitchenlab.core.ui.share

private val whitespace = Regex("\\s+")

/** "Garlic – 5 cloves (sliced)". An empty [amount] or [note] is left out. */
fun listLine(name: String, amount: String = "", note: String = ""): String = buildString {
    append(name)
    if (amount.isNotBlank()) append(" – ").append(amount)
    if (note.isNotBlank()) append(" (").append(note).append(")")
}

/**
 * One item in each line and nothing else, because Google Keep makes a checkbox of every line, and would keep
 * a list mark as part of the item.
 */
fun listText(lines: List<String>): String =
    lines.map { it.replace(whitespace, " ").trim() }.filter { it.isNotEmpty() }.joinToString("\n")
