package io.buszi.kitchenlab.core.model.text

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SearchQueryTest {

    @Test
    fun ignoresCaseDiacriticsAndExtraSpaces() {
        assertTrue(SearchQuery("  NEAPOLITANSKA ").matches("Pizza neapolitańska"))
        assertTrue(SearchQuery("okrągła").matches("okragla"))
        assertTrue(SearchQuery("   ").isEmpty)
        assertTrue(SearchQuery("").matches("anything"))
    }

    @Test
    fun needsEveryWordInAnyOfTheTexts() {
        assertTrue(SearchQuery("roman pizza").matches("Pizza", "roman, pan"))
        assertFalse(SearchQuery("roman pasta").matches("Pizza", "roman, pan"))
    }
}
