package io.buszi.kitchenlab.core.ui.component

/**
 * @property count the number shown next to [label], or 0 for none.
 * @property testTag also the prefix of the `_count` tag.
 */
data class CountedTab(val label: String, val count: Int, val testTag: String)
