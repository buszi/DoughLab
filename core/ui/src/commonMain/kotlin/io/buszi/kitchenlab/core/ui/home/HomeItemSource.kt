package io.buszi.kitchenlab.core.ui.home

import kotlinx.coroutines.flow.Flow

/**
 * What a section of the app has for Home. Bind implementations with `@Single(binds = [HomeItemSource::class])`, and Home
 * collects them.
 */
interface HomeItemSource {
    /** Everything being made or planned for a date, in any order. Its texts are in the language used when collecting starts. */
    fun observeItems(): Flow<List<HomeItemUi>>

    /** The shopping lists of the same items. Those that can't be read are left out. */
    fun observeShopping(): Flow<List<HomeShoppingUi>>

    /** Ticks an ingredient of an item of this source, on its own screen too. */
    suspend fun setIngredientChecked(itemId: String, ingredientId: String, isChecked: Boolean)
}
