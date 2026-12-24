package io.buszi.kitchenlab.feature.dough.archive

import io.buszi.kitchenlab.core.model.photo.PhotoOwner
import io.buszi.kitchenlab.core.model.plan.SavedPlanSummary
import io.buszi.kitchenlab.core.model.planner.PlannerCategory
import io.buszi.kitchenlab.core.model.planner.PlannerRegistry
import io.buszi.kitchenlab.core.model.result.CookingResult
import io.buszi.kitchenlab.core.model.text.TextResolver
import io.buszi.kitchenlab.core.ui.archive.model.ArchiveItemUi
import io.buszi.kitchenlab.core.ui.archive.model.ArchiveUiState
import io.buszi.kitchenlab.feature.dough.FakePhotoRepository
import io.buszi.kitchenlab.feature.dough.FakePlanRepository
import io.buszi.kitchenlab.feature.dough.FakePlanRoute
import io.buszi.kitchenlab.feature.dough.FakePlanner
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.days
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
import org.jetbrains.compose.resources.StringResource

@OptIn(ExperimentalCoroutinesApi::class)
class BakeArchiveViewModelTest {

    private val christmas = Instant.parse("2026-12-25T18:00:00Z")
    private val bakes = MutableStateFlow(
        listOf(
            bake("3", "napoletana", "Christmas dinner", christmas, CookingResult(5)),
            bake("2", "teglia", "Sunday teglia", christmas - 5.days, CookingResult(2, "Żółty ser się przypalił")),
            bake("1", "napoletana", "Friday dinner", christmas - 7.days, CookingResult()),
        ),
    )
    private val photos = FakePhotoRepository()
    private var language = "en"

    private val viewModel by lazy {
        BakeArchiveViewModel(
            registry = PlannerRegistry(listOf("napoletana", "teglia").map { FakePlanner(it, PlannerCategory.PIZZA, tags = "") }),
            textResolver = object : TextResolver {
                override suspend fun resolve(resource: StringResource) = "$language-${resource.key}"
            },
            planRepository = FakePlanRepository(finishedBakes = bakes),
            photoRepository = photos,
        )
    }

    private val state get() = viewModel.uiState.value

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun test(body: suspend TestScope.() -> Unit) = runTest(UnconfinedTestDispatcher()) {
        backgroundScope.launch { viewModel.uiState.collect {} }
        viewModel.onLanguageChange("en")
        body()
    }

    @Test
    fun showsTheMainPhotos() = test {
        photos.add(PhotoOwner.Bake("2"), listOf("a", "b"))
        assertEquals(listOf(null, "a.jpg", null), state.items.map { it.photoPath })
    }

    @Test
    fun listsBakesWithTheLatestFirst() = test {
        assertEquals(listOf("3", "2", "1"), state.items.map { it.id })
        assertEquals(ArchiveItemUi("3", "Christmas dinner", "4 balls", christmas, CookingResult(5)), state.items.first())
        assertEquals(FakePlanRoute("3"), viewModel.routeOf("3"))
    }

    @Test
    fun showsWhenABakeFinishedEarlyWasReallyMade() = test {
        val finishedAt = christmas - 1.days
        bakes.value = listOf(bakes.value.first().copy(finishedAt = finishedAt))
        assertEquals(finishedAt, state.items.single().cookedAt)
    }

    @Test
    fun searchesTitlesAndNotes() = test {
        viewModel.onQueryChange("dinner")
        assertEquals(listOf("3", "1"), state.items.map { it.id })

        viewModel.onQueryChange("zolty SER")
        assertEquals(listOf("2"), state.items.map { it.id })

        viewModel.onQueryChange("rye")
        assertEquals(ArchiveUiState(isLoading = false, isFiltered = true), state)
    }

    @Test
    fun canBeEmpty() = test {
        bakes.value = emptyList()
        assertEquals(ArchiveUiState(isLoading = false), state)
    }

    @Test
    fun aBakeWithUnreadableSettingsIsNamedAfterItsPlanner() = test {
        bakes.value = listOf(bakes.value.first().copy(configJson = ""))
        assertEquals("en-title_napoletana", state.items.single().summary)
        assertEquals(FakePlanRoute("3"), viewModel.routeOf("3"))

        language = "pl"
        viewModel.onLanguageChange("pl")
        assertEquals("pl-title_napoletana", state.items.single().summary)
    }

    @Test
    fun aBakeOfARemovedPlannerIsListedButCannotBeOpened() = test {
        bakes.value = listOf(bakes.value.first().copy(plannerId = "removed"))
        assertEquals("", state.items.single().summary)
        assertFalse(state.items.single().canOpen)
        assertNull(viewModel.routeOf("3"))
    }

    private fun bake(id: String, plannerId: String, title: String, bakeAt: Instant, result: CookingResult) = SavedPlanSummary(
        id = id,
        plannerId = plannerId,
        title = title,
        targetBakeAt = bakeAt,
        configJson = "4 balls",
        ingredientCount = 8,
        checkedCount = 2,
        finishedAt = bakeAt + 1.days,
        result = result,
    )
}
