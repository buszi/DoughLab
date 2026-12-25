package io.buszi.kitchenlab.feature.dough.overview

import io.buszi.kitchenlab.core.database.repository.PhotoRepository
import io.buszi.kitchenlab.core.database.repository.PlanRepository
import io.buszi.kitchenlab.core.math.dough.DoughPlanner
import io.buszi.kitchenlab.core.model.plan.SavedPlan
import io.buszi.kitchenlab.core.model.plan.SavedPlanSummary
import io.buszi.kitchenlab.core.model.planner.PlannerCategory
import io.buszi.kitchenlab.core.model.planner.PlannerDescriptor
import io.buszi.kitchenlab.core.model.planner.PlannerRegistry
import io.buszi.kitchenlab.core.model.session.FermentationSessionTracker
import io.buszi.kitchenlab.core.ui.home.HomeIngredientUi
import io.buszi.kitchenlab.core.ui.home.HomeItemSource
import io.buszi.kitchenlab.core.ui.home.HomeItemUi
import io.buszi.kitchenlab.core.ui.home.HomeShoppingUi
import io.buszi.kitchenlab.core.ui.home.HomeStepUi
import io.buszi.kitchenlab.core.ui.resources.Res
import io.buszi.kitchenlab.core.ui.resources.ic_basket
import kotlin.time.Instant
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import org.koin.core.annotation.Provided
import org.koin.core.annotation.Single

/** Active bakes of every category. */
@Single(binds = [HomeItemSource::class])
internal class BakeHomeItemSource(
    private val planRepository: PlanRepository,
    private val photoRepository: PhotoRepository,
    private val plannerRegistry: PlannerRegistry,
    @Provided private val sessionTracker: FermentationSessionTracker,
) : HomeItemSource {

    override fun observeItems(): Flow<List<HomeItemUi>> = combine(
        planRepository.observePlans(),
        sessionTracker.activeSession.map { it?.planId }.distinctUntilChanged(),
        photoRepository.observeBakePictures(),
    ) { plans, timedId, pictures ->
        plans.mapNotNull { plan -> plan.targetBakeAt?.let { plan.toItem(bakeAt = it, isTimerRunning = plan.id == timedId, pictures.ofSources[plan.sourcePlanId]) } }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeShopping(): Flow<List<HomeShoppingUi>> = planRepository.observePlans()
        .map { plans -> plans.filter { it.targetBakeAt != null }.map { it.id } }
        .distinctUntilChanged()
        .flatMapLatest { ids ->
            if (ids.isEmpty()) return@flatMapLatest flowOf(emptyList())
            combine(combine(ids.map { planRepository.observePlan(it) }) { it.filterNotNull() }, photoRepository.observeBakePictures()) { bakes, pictures ->
                bakes.mapNotNull { it.toShopping(pictures.ofSources[it.sourcePlanId]) }
            }
        }

    /** The ids of a bake's ingredients are its own, so they are enough to find one. */
    override suspend fun setIngredientChecked(itemId: String, ingredientId: String, isChecked: Boolean) =
        planRepository.setIngredientChecked(ingredientId, isChecked)

    private suspend fun SavedPlan.toShopping(photoPath: String?): HomeShoppingUi? {
        val planner = plannerRegistry.planners.find { it.id == plannerId }
        return HomeShoppingUi(
            itemId = id,
            title = title,
            at = targetBakeAt ?: return null,
            look = BakeLook(planner?.category ?: PlannerCategory.OTHER, planner?.iconRes),
            ingredients = ingredients.map {
                HomeIngredientUi(
                    id = it.id,
                    name = planner?.ingredientName(it.nameKey) ?: it.nameKey,
                    isChecked = it.isChecked,
                    texts = ToppingTexts(it.amountGrams),
                    icon = planner?.ingredientIcon(it.nameKey) ?: Res.drawable.ic_basket,
                )
            },
            photoPath = photoPath,
        )
    }

    private suspend fun SavedPlanSummary.toItem(bakeAt: Instant, isTimerRunning: Boolean, photoPath: String?): HomeItemUi {
        val planner = plannerRegistry.planners.find { it.id == plannerId }
        return HomeItemUi(
            id = id,
            title = title,
            summary = planner?.describePlan(configJson).orEmpty(),
            at = bakeAt,
            steps = planner?.steps(configJson, bakeAt).orEmpty(),
            checkedCount = checkedCount,
            ingredientCount = ingredientCount,
            route = planner?.planRoute(id, showTimeline = true),
            look = BakeLook(planner?.category ?: PlannerCategory.OTHER, planner?.iconRes),
            isTimerRunning = isTimerRunning,
            photoPath = photoPath,
        )
    }

    private suspend fun PlannerDescriptor.steps(configJson: String, bakeAt: Instant): List<HomeStepUi>? {
        val timeline = (this as? DoughPlanner)?.readConfig(configJson)?.timeline(bakeAt) ?: return null
        return timeline.steps.map { HomeStepUi(stepTitle(it.titleKey), timeline.startOf(it), it.temperatureCelsius) }
    }
}
