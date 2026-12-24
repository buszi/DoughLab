package io.buszi.kitchenlab.feature.home.shopping

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.buszi.kitchenlab.core.model.time.TimeCalculator
import io.buszi.kitchenlab.core.ui.home.HomeShoppingUi
import io.buszi.kitchenlab.feature.home.HomeItemSources
import io.buszi.kitchenlab.feature.home.isOverBy
import io.buszi.kitchenlab.feature.home.shopping.model.ShoppingUiState
import kotlin.time.Instant
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.android.annotation.KoinViewModel

@OptIn(ExperimentalCoroutinesApi::class)
@KoinViewModel
class ShoppingViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val sources: HomeItemSources,
    timeCalculator: TimeCalculator,
) : ViewModel() {

    private val textLoads = MutableStateFlow(0)

    /** What has been on the list since it was opened. It stays there when ticked, so that a mistake can be undone. */
    private var listed: Set<String>
        get() = savedStateHandle.get<ArrayList<String>>("listed").orEmpty().toSet()
        set(value) = savedStateHandle.set("listed", ArrayList(value))

    val uiState: StateFlow<ShoppingUiState> = combine(
        textLoads.filter { it > 0 }.flatMapLatest { sources.observeShopping() },
        timeCalculator.everyMinute(),
        ::createState,
    ).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ShoppingUiState())

    /** Call on start and whenever the app's language changes. */
    fun loadTexts() = textLoads.update { it + 1 }

    fun onCheckedChange(itemId: String, ingredientId: String, isChecked: Boolean) {
        viewModelScope.launch { sources.setIngredientChecked(itemId, ingredientId, isChecked) }
    }

    private fun createState(all: List<HomeShoppingUi>, now: Instant): ShoppingUiState {
        val open = all.filterNot { it.at.isOverBy(now) }
        listed += open.flatMap { group -> group.ingredients.filterNot { it.isChecked }.map { group.keyOf(it.id) } }
        val shown = listed
        return ShoppingUiState(
            isLoading = false,
            groups = open
                .map { group -> group.copy(ingredients = group.ingredients.filter { group.keyOf(it.id) in shown }) }
                .filter { it.ingredients.isNotEmpty() }
                .sortedBy { it.at },
        )
    }

    /** Two copies of a recipe have ingredients with the same ids. */
    private fun HomeShoppingUi.keyOf(ingredientId: String) = "$itemId/$ingredientId"
}
