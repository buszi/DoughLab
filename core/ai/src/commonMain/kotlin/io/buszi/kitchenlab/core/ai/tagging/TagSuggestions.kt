package io.buszi.kitchenlab.core.ai.tagging

/**
 * The tags found so far that a recipe could have.
 *
 * @property tagNames in the order they were found.
 * @property method how they were found, or null if no tag was checked yet.
 */
data class TagSuggestions(val tagNames: List<String> = emptyList(), val method: TagCheckMethod? = null)
