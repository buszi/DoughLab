package io.buszi.kitchenlab.feature.home

import io.buszi.kitchenlab.core.ui.home.HomeItemSource
import io.buszi.kitchenlab.core.ui.home.HomeItemUi
import io.buszi.kitchenlab.core.ui.home.HomeShoppingUi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import org.koin.core.annotation.Provided
import org.koin.core.annotation.Single

/** Those of all sections in the app. `@Provided` for the same reason as in `PlannerRegistry`. */
@Single
class HomeItemSources(@Provided private val sources: List<HomeItemSource>) {
    fun observeItems(): Flow<List<HomeItemUi>> =
        if (sources.isEmpty()) flowOf(emptyList()) else combine(sources.map { it.observeItems() }) { it.toList().flatten() }

    fun observeShopping(): Flow<List<HomeShoppingUi>> =
        if (sources.isEmpty()) flowOf(emptyList()) else combine(sources.map { it.observeShopping() }) { it.toList().flatten() }

    suspend fun setIngredientChecked(itemId: String, ingredientId: String, isChecked: Boolean) {
        val source = sources.find { source -> source.observeItems().first().any { it.id == itemId } }
        source?.setIngredientChecked(itemId, ingredientId, isChecked)
    }
}
