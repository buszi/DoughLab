package io.buszi.kitchenlab.assistant

/**
 * Finds [WrittenCall]s, such as `updateIngredientChecked{ingredientName:<ctrl46>Salt<ctrl46>,checked:true}`.
 * Gemini Nano sometimes forgets the control token that starts a call, and then AICore takes the call for text.
 */
class WrittenCallParser private constructor(private val text: String, private var position: Int) {

    private fun parseObject(): Map<String, Any> {
        expect('{')
        val values = mutableMapOf<String, Any>()
        while (!skip('}')) {
            val key = parseText(end = ":")
            expect(':')
            parseValue()?.let { values[key] = it }
            skip(',')
        }
        return values
    }

    private fun parseList(): List<Any> {
        expect('[')
        val values = mutableListOf<Any>()
        while (!skip(']')) {
            parseValue()?.let { values += it }
            skip(',')
        }
        return values
    }

    private fun parseValue(): Any? {
        skipSpaces()
        val isQuoted = QUOTE.matchesAt(text, position)
        return when (text.getOrNull(position)) {
            '{' -> parseObject()
            '[' -> parseList()
            else -> {
                val value = parseText(end = ",}]")
                if (isQuoted) value else value.toBooleanStrictOrNull() ?: value.toIntOrNull() ?: value.toDoubleOrNull() ?: value.takeIf { it != "null" }
            }
        }
    }

    /** Reads up to the closing quote, or to one of the [end] characters if there are no quotes. */
    private fun parseText(end: String): String {
        skipSpaces()
        val quote = QUOTE.matchAt(text, position)
        val start = quote?.let { it.range.last + 1 } ?: position
        val stop = if (quote != null) {
            QUOTE.find(text, start)?.also { position = it.range.last + 1 }?.range?.first
        } else {
            text.indexOfAny(end.toCharArray(), start).takeIf { it >= 0 }?.also { position = it }
        }
        requireNotNull(stop) { "Unfinished function call" }
        return text.substring(start, stop).trim()
    }

    private fun expect(char: Char) = require(skip(char)) { "Expected $char in a function call" }

    private fun skip(char: Char): Boolean {
        skipSpaces()
        require(position < text.length) { "Unfinished function call" }
        return (text[position] == char).also { if (it) position++ }
    }

    private fun skipSpaces() {
        while (position < text.length && text[position].isWhitespace()) position++
    }

    companion object {
        private val QUOTE = Regex("""<ctrl46>|"""")

        /**
         * @param names the functions the model may call.
         * @throws IllegalArgumentException if a call is damaged.
         */
        fun parse(text: String, names: Set<String>): List<WrittenCall> {
            val start = Regex("""\b(${names.joinToString("|")})\s*(?=\{)""")
            val calls = mutableListOf<WrittenCall>()
            var match = start.find(text)
            while (match != null) {
                val parser = WrittenCallParser(text, match.range.last + 1)
                calls += WrittenCall(match.groupValues[1], parser.parseObject())
                match = start.find(text, parser.position)
            }
            return calls
        }
    }
}
