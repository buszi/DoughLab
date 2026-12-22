package io.buszi.kitchenlab.core.ai.usecase

import io.buszi.kitchenlab.core.ai.model.PlannerInfo
import io.buszi.kitchenlab.core.model.planner.PlannerRegistry
import io.buszi.kitchenlab.core.model.text.SearchQuery
import io.buszi.kitchenlab.core.model.text.TextResolver
import org.koin.core.annotation.Factory

/** Lists the planners in the app, or only those that match a search. */
@Factory
class ListPlannersUseCase(private val registry: PlannerRegistry, private val textResolver: TextResolver) {
    suspend operator fun invoke(query: String? = null): List<PlannerInfo> {
        val search = SearchQuery(query.orEmpty())
        return registry.planners.mapNotNull { planner ->
            val info = PlannerInfo(
                id = planner.id,
                title = textResolver.resolve(planner.titleRes),
                description = textResolver.resolve(planner.subtitleRes),
                category = planner.category.name.lowercase(),
            )
            val tags = planner.searchTagsRes.map { textResolver.resolve(it) }
            info.takeIf { search.matches(it.title, it.description, it.category, *tags.toTypedArray()) }
        }
    }
}
