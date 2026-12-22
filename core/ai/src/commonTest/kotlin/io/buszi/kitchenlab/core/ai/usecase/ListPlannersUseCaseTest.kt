package io.buszi.kitchenlab.core.ai.usecase

import io.buszi.kitchenlab.core.ai.fakeRegistry
import io.buszi.kitchenlab.core.ai.model.PlannerInfo
import io.buszi.kitchenlab.core.model.text.TextResolver
import kotlinx.coroutines.test.runTest
import org.jetbrains.compose.resources.StringResource
import kotlin.test.Test
import kotlin.test.assertEquals

class ListPlannersUseCaseTest {

    private val listPlanners = ListPlannersUseCase(
        registry = fakeRegistry,
        textResolver = object : TextResolver {
            override suspend fun resolve(resource: StringResource) = resource.key
        },
    )

    private suspend fun ids(query: String?) = listPlanners(query).map { it.id }

    @Test
    fun listsEverythingWithoutAQuery() = runTest {
        assertEquals(PlannerInfo("pizza_napoletana", "Pizza Napoletana", "About Pizza Napoletana", "pizza"), listPlanners().first())
        assertEquals(listOf("pizza_napoletana", "pizza_teglia", "focaccia"), ids(null))
        assertEquals(listOf("pizza_napoletana", "pizza_teglia", "focaccia"), ids(" "))
    }

    @Test
    fun searchesTitlesTagsAndCategories() = runTest {
        assertEquals(listOf("pizza_teglia"), ids("teglia"))
        assertEquals(listOf("pizza_napoletana"), ids("NEAPOLITANSKA pizza"))
        assertEquals(listOf("pizza_napoletana", "pizza_teglia"), ids("pizza"))
        assertEquals(listOf("focaccia"), ids("focaccia"))
        assertEquals(emptyList(), ids("bagel"))
    }
}
