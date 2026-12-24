package io.buszi.kitchenlab.feature.home

import io.buszi.kitchenlab.core.ui.home.HomeItemSource
import io.buszi.kitchenlab.core.ui.home.HomeItemUi
import io.buszi.kitchenlab.core.ui.home.HomeShoppingUi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/** The summary of each item is the [language] used when collecting started. */
internal class FakeHomeItemSource(
    private val items: MutableStateFlow<List<HomeItemUi>>,
    private val shopping: MutableStateFlow<List<HomeShoppingUi>> = MutableStateFlow(emptyList()),
    private val language: () -> String = { "" },
) : HomeItemSource {
    override fun observeItems(): Flow<List<HomeItemUi>> {
        val used = language()
        return items.map { all -> all.map { it.copy(summary = used) } }
    }

    override fun observeShopping() = shopping

    override suspend fun setIngredientChecked(itemId: String, ingredientId: String, isChecked: Boolean) = shopping.update { groups ->
        check(groups.any { it.itemId == itemId }) { "$itemId belongs to another source" }
        groups.map { group ->
            if (group.itemId != itemId) group else group.copy(ingredients = group.ingredients.map { if (it.id == ingredientId) it.copy(isChecked = isChecked) else it })
        }
    }
}
