package io.buszi.kitchenlab.feature.dough.overview

import io.buszi.kitchenlab.core.math.dough.DoughConfig
import io.buszi.kitchenlab.core.math.dough.DoughPlanner
import io.buszi.kitchenlab.core.math.timeline.PrepTimeline
import io.buszi.kitchenlab.core.model.calculation.PrepStep
import io.buszi.kitchenlab.core.model.ingredient.IngredientItem
import io.buszi.kitchenlab.core.model.ingredient.IngredientRole
import io.buszi.kitchenlab.core.model.plan.SavedPlan
import io.buszi.kitchenlab.core.model.plan.SavedPlanSummary
import io.buszi.kitchenlab.core.model.planner.PlannerCategory
import io.buszi.kitchenlab.core.model.planner.PlannerDescriptor
import io.buszi.kitchenlab.core.model.planner.PlannerRegistry
import io.buszi.kitchenlab.core.model.session.FermentationSession
import io.buszi.kitchenlab.core.model.session.SessionStep
import io.buszi.kitchenlab.core.ui.home.HomeStepUi
import io.buszi.kitchenlab.feature.dough.FakePhotoRepository
import io.buszi.kitchenlab.feature.dough.FakePlanRepository
import io.buszi.kitchenlab.feature.dough.FakePlanRoute
import io.buszi.kitchenlab.feature.dough.FakePlanner
import io.buszi.kitchenlab.feature.dough.FakeSessionTracker
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest

class BakeHomeItemSourceTest {

    private val bakeAt = Instant.parse("2026-12-26T18:00:00Z")
    private val plans = MutableStateFlow(listOf(plan("plan", bakeAt = null), plan("bake", bakeAt)))
    private val photos = FakePhotoRepository()
    private val sessionTracker = FakeSessionTracker()
    private val source = BakeHomeItemSource(FakePlanRepository(plans), photos, PlannerRegistry(listOf(FakeDough(), FakePlanner("pasta", PlannerCategory.PASTA, "noodles"))), sessionTracker)

    @Test
    fun listsBakesWithTheirSteps() = runTest {
        val bake = source.observeItems().first().single()

        assertEquals("bake", bake.id)
        assertEquals(bakeAt - 24.hours, bake.startsAt)
        assertEquals(listOf(HomeStepUi("step-fridge", bakeAt - 24.hours, 4.0), HomeStepUi("step-bake", bakeAt)), bake.steps)
        assertEquals(FakePlanRoute("bake", showTimeline = true), bake.route)
        assertEquals(PlannerCategory.PIZZA, (bake.look as BakeLook).category)
    }

    @Test
    fun aBakeShowsThePictureOfItsPlan() = runTest {
        plans.value += plan("other", bakeAt).copy(sourcePlanId = "plan")
        photos.sourcePictures.value = mapOf("plan" to "a.jpg")
        assertEquals(mapOf("bake" to null, "other" to "a.jpg"), source.observeItems().first().associate { it.id to it.photoPath })
    }

    @Test
    fun marksTheOneWithTheTimer() = runTest {
        plans.value += plan("other", bakeAt)
        sessionTracker.start(FermentationSession("other", "dough", "Other", listOf(SessionStep("bake", bakeAt))))

        assertEquals(mapOf("bake" to false, "other" to true), source.observeItems().first().associate { it.id to it.isTimerRunning })
    }

    @Test
    fun listsBakesItCannotRead() = runTest {
        plans.value = listOf(plan("damaged", bakeAt, configJson = "{}"), plan("not a dough", bakeAt, "pasta"), plan("removed", bakeAt, "removed"))
        val (damaged, pasta, removed) = source.observeItems().first()

        for (item in listOf(damaged, pasta, removed)) assertEquals(bakeAt to emptyList(), item.startsAt to item.steps)
        assertEquals(FakePlanRoute("damaged", showTimeline = true), damaged.route)
        assertNull(removed.route)
        assertNull(removed.look.icon)
    }

    @Test
    fun givesTheShoppingListOfEachBake() = runTest {
        val cheese = IngredientItem("cheese", "cheese", amountGrams = 320.0, role = IngredientRole.TOPPING, isChecked = true)
        val bake = SavedPlan("bake", "dough", "Bake", bakeAt, "a dough", emptyList(), listOf(cheese), Instant.DISTANT_PAST, Instant.DISTANT_PAST, sourcePlanId = "plan")
        val saved = MutableStateFlow<SavedPlan?>(bake)
        val repository = FakePlanRepository(plans, savedPlans = mapOf("bake" to saved))
        val source = BakeHomeItemSource(repository, photos, PlannerRegistry(listOf(FakeDough())), sessionTracker)

        val shopping = source.observeShopping().first().single()
        assertEquals("bake" to bakeAt, shopping.itemId to shopping.at)
        assertNull(shopping.photoPath)
        photos.sourcePictures.value = mapOf("plan" to "a.jpg")
        assertEquals("a.jpg", source.observeShopping().first().single().photoPath)
        shopping.ingredients.single().run {
            assertEquals("name-cheese" to true, name to isChecked)
            assertEquals(ToppingTexts(320.0), texts)
        }
        source.setIngredientChecked("bake", "cheese", isChecked = false)
        assertEquals(listOf("cheese" to false), repository.ticks)

        // Just deleted, or without any bakes.
        saved.value = null
        assertEquals(emptyList(), source.observeShopping().first())
        plans.value = emptyList()
        assertEquals(emptyList(), source.observeShopping().first())
    }

    private fun plan(id: String, bakeAt: Instant?, plannerId: String = "dough", configJson: String = "a dough") =
        SavedPlanSummary(id, plannerId, id, bakeAt, configJson, ingredientCount = 8, checkedCount = 2)

    private class FakeDough(private val planner: FakePlanner = FakePlanner("dough", PlannerCategory.PIZZA, "dough")) : DoughPlanner, PlannerDescriptor by planner {
        override fun readConfig(configJson: String): DoughConfig? = if (configJson == "{}") null else FakeConfig
    }

    private object FakeConfig : DoughConfig {
        override fun timeline(bakeAt: Instant) =
            PrepTimeline(bakeAt - 24.hours, listOf(PrepStep(0, "fridge", 0, 1440, 4.0), PrepStep(1, "bake", 1440)))

        override val plannerId get() = error("Not used")
        override val batch get() = error("Not used")
        override val hydrationPercent get() = error("Not used")
        override val usesBiga get() = error("Not used")
        override val fermentation get() = error("Not used")
        override val yeastPercentOverride get() = error("Not used")
        override val classicToppings get() = error("Not used")
        override val toppingScales get() = error("Not used")
        override fun calculate() = error("Not used")
        override fun toJson() = error("Not used")
    }
}
