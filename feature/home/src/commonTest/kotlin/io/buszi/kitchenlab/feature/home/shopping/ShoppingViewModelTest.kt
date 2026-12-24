package io.buszi.kitchenlab.feature.home.shopping

import androidx.compose.runtime.Composable
import androidx.lifecycle.SavedStateHandle
import io.buszi.kitchenlab.core.model.time.TimeCalculator
import io.buszi.kitchenlab.core.ui.home.HomeIngredientTexts
import io.buszi.kitchenlab.core.ui.home.HomeIngredientUi
import io.buszi.kitchenlab.core.ui.home.HomeItemUi
import io.buszi.kitchenlab.core.ui.home.HomeShoppingUi
import io.buszi.kitchenlab.feature.home.FakeHomeItemSource
import io.buszi.kitchenlab.feature.home.FakeLook
import io.buszi.kitchenlab.feature.home.HomeItemSources
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Clock
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.TimeZone

@OptIn(ExperimentalCoroutinesApi::class)
class ShoppingViewModelTest {

    private val now = Instant.parse("2026-12-24T18:00:00Z")
    private val bakes = MutableStateFlow(listOf(shopping("bake", at = now + 24.hours, ingredient("cheese"), ingredient("basil", isChecked = true))))
    // Two copies of one recipe have ingredients with the same ids.
    private val recipes = MutableStateFlow(
        listOf(shopping("soup", at = now + 1.hours, ingredient("beans")), shopping("soup again", at = now + 48.hours, ingredient("beans"))),
    )
    private val savedState = SavedStateHandle()
    private val viewModel by lazy { viewModel() }

    private fun viewModel() = ShoppingViewModel(
        savedStateHandle = savedState,
        sources = HomeItemSources(listOf(source(bakes), source(recipes))),
        timeCalculator = TimeCalculator(object : Clock { override fun now() = now }, timeZoneProvider = { TimeZone.UTC }),
    )

    private fun source(shopping: MutableStateFlow<List<HomeShoppingUi>>) = FakeHomeItemSource(
        items = MutableStateFlow(shopping.value.map { HomeItemUi(it.itemId, it.title, "", it.at, emptyList(), 0, 0, route = null, FakeLook) }),
        shopping = shopping,
    )

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun test(body: TestScope.() -> Unit) = runTest(UnconfinedTestDispatcher()) {
        backgroundScope.launch { viewModel.uiState.collect {} }
        viewModel.loadTexts()
        body()
    }

    /** What is on the list, and whether it is ticked. */
    private val list get() = viewModel.uiState.value.groups.map { group -> group.itemId to group.ingredients.associate { it.id to it.isChecked } }

    @Test
    fun listsWhatIsNotTickedTheNextMealFirst() = test {
        assertEquals(listOf("soup" to mapOf("beans" to false), "bake" to mapOf("cheese" to false), "soup again" to mapOf("beans" to false)), list)
    }

    @Test
    fun tickingChangesOnlyThatItemAndCanBeUndone() = test {
        viewModel.onCheckedChange("soup", "beans", isChecked = true)
        viewModel.onCheckedChange("bake", "cheese", isChecked = true)
        assertEquals(listOf("soup" to mapOf("beans" to true), "bake" to mapOf("cheese" to true), "soup again" to mapOf("beans" to false)), list)
        assertEquals(true, bakes.value.single().ingredients.first().isChecked)

        viewModel.onCheckedChange("soup", "beans", isChecked = false)
        assertEquals("soup" to mapOf("beans" to false), list.first())
    }

    @Test
    fun whatWasTickedIsStillThereAfterAndroidEndedTheAppButNotWhenOpenedAgain() = test {
        viewModel.onCheckedChange("bake", "cheese", isChecked = true)
        val restored = viewModel()
        val reopened = ShoppingViewModelTest().also { it.bakes.value = bakes.value }.viewModel
        for (opened in listOf(restored, reopened)) {
            backgroundScope.launch { opened.uiState.collect {} }
            opened.loadTexts()
        }

        assertEquals(listOf("soup", "bake", "soup again"), restored.uiState.value.groups.map { it.itemId })
        assertEquals(listOf("soup", "soup again"), reopened.uiState.value.groups.map { it.itemId })
    }

    @Test
    fun followsTicksAndItemsChangedElsewhere() = test {
        bakes.value = listOf(shopping("bake", at = now + 24.hours, ingredient("cheese", isChecked = true), ingredient("basil"), ingredient("ham")))
        assertEquals("bake" to mapOf("cheese" to true, "basil" to false, "ham" to false), list[1])

        bakes.value = emptyList()
        assertEquals(listOf("soup", "soup again"), list.map { it.first })
    }

    @Test
    fun leavesOutWhatIsOver() = test {
        recipes.value = listOf(shopping("eaten", at = now - 1.hours, ingredient("beans")))
        assertEquals(listOf("bake"), list.map { it.first })
    }

    private fun shopping(id: String, at: Instant, vararg ingredients: HomeIngredientUi) = HomeShoppingUi(id, id, at, FakeLook, ingredients.toList())

    private fun ingredient(id: String, isChecked: Boolean = false) = HomeIngredientUi(id, id, isChecked, FakeTexts)

    private object FakeTexts : HomeIngredientTexts {
        override val amount: String
            @Composable get() = error("Not used")
        override val note: String
            @Composable get() = error("Not used")
    }
}
