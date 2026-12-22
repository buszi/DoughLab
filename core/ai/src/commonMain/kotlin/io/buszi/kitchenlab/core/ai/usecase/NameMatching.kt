package io.buszi.kitchenlab.core.ai.usecase

import io.buszi.kitchenlab.core.model.text.SearchQuery

/**
 * Finds what the user meant by [name], ignoring case and Polish diacritics. Exact names win over partial ones.
 *
 * @return everything with the matching name, or nothing.
 * @throws IllegalArgumentException if [name] is blank or fits several different names.
 */
internal fun <T> List<T>.matching(name: String, nameOf: (T) -> String): List<T> {
    val query = SearchQuery(name)
    require(!query.isEmpty) { "The name must not be empty" }
    val exact = filter { nameOf(it).trim().equals(name.trim(), ignoreCase = true) }
    if (exact.isNotEmpty()) return exact
    val partial = filter { query.matches(nameOf(it)) }
    val names = partial.map(nameOf).distinct()
    require(names.size <= 1) { "\"$name\" could be any of: ${names.joinToString()}" }
    return partial
}
