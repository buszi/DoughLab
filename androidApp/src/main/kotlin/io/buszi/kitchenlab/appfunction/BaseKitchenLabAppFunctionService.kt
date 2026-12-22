package io.buszi.kitchenlab.appfunction

import androidx.appfunctions.AppFunctionAccessLevel
import androidx.appfunctions.AppFunctionDeclaration
import androidx.appfunctions.AppFunctionElementNotFoundException
import androidx.appfunctions.AppFunctionInvalidArgumentException
import androidx.appfunctions.AppFunctionService
import androidx.appfunctions.AppFunctionServiceEntryPoint
import androidx.appfunctions.ExperimentalAppFunctionsApi
import androidx.appfunctions.metadata.AppFunctionMetadata
import io.buszi.kitchenlab.appfunction.model.AppFunctionChecklist
import io.buszi.kitchenlab.appfunction.model.AppFunctionDoughCalculation
import io.buszi.kitchenlab.appfunction.model.AppFunctionDoughRequest
import io.buszi.kitchenlab.appfunction.model.AppFunctionPlan
import io.buszi.kitchenlab.appfunction.model.AppFunctionPlannerSummary
import io.buszi.kitchenlab.appfunction.model.AppFunctionSavedPlan
import io.buszi.kitchenlab.appfunction.model.toAppFunction
import io.buszi.kitchenlab.appfunction.model.toRequest
import io.buszi.kitchenlab.core.ai.usecase.CalculatePizzaDoughUseCase
import io.buszi.kitchenlab.core.ai.usecase.CreateAndSavePizzaPlanUseCase
import io.buszi.kitchenlab.core.ai.usecase.GetSavedPlanChecklistUseCase
import io.buszi.kitchenlab.core.ai.usecase.GetSavedPlanUseCase
import io.buszi.kitchenlab.core.ai.usecase.ListPlannersUseCase
import io.buszi.kitchenlab.core.ai.usecase.UpdateIngredientCheckedUseCase
import io.buszi.kitchenlab.core.model.time.TimeCalculator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.datetime.toJavaLocalDateTime
import org.koin.android.ext.android.inject

/**
 * What the in-app assistant can do. The compiler generates `KitchenLabAppFunctionService` from it, and the
 * model reads the KDoc of everything annotated here. Other apps can't call these functions.
 */
@OptIn(ExperimentalAppFunctionsApi::class)
@AppFunctionServiceEntryPoint(
    serviceName = "KitchenLabAppFunctionService",
    appFunctionXmlFileName = "kitchenlab_app_functions",
)
abstract class BaseKitchenLabAppFunctionService : AppFunctionService() {
    private val listPlannersUseCase: ListPlannersUseCase by inject()
    private val calculateDough: CalculatePizzaDoughUseCase by inject()
    private val createPlan: CreateAndSavePizzaPlanUseCase by inject()
    private val getPlan: GetSavedPlanUseCase by inject()
    private val getChecklist: GetSavedPlanChecklistUseCase by inject()
    private val updateChecked: UpdateIngredientCheckedUseCase by inject()
    private val timeCalculator: TimeCalculator by inject()

    /**
     * Lists the dough planners available in the app.
     *
     * @param query Words to search for in planner names, descriptions and categories, such as "roman pizza".
     *   If null, returns every planner.
     * @return The matching planners, or an empty list if none match.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    @AppFunctionAccessLevel(AppFunctionMetadata.ACCESS_LEVEL_SELF, isCompatEnforcementEnabled = true)
    suspend fun listPlanners(query: String? = null): List<AppFunctionPlannerSummary> = execute {
        listPlannersUseCase(query).map { it.toAppFunction() }
    }

    /**
     * Calculates how much flour, water, salt, fresh yeast and oil a pizza or focaccia dough needs, without saving anything.
     *
     * @param dough The dough to calculate, such as 4 napoletana balls at 68% hydration.
     * @return The amounts in grams.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    @AppFunctionAccessLevel(AppFunctionMetadata.ACCESS_LEVEL_SELF, isCompatEnforcementEnabled = true)
    suspend fun calculatePizzaDough(dough: AppFunctionDoughRequest): AppFunctionDoughCalculation = execute {
        calculateDough(dough.toRequest()).toAppFunction()
    }

    /**
     * Creates a pizza or focaccia plan and saves it in the app, with the dough, its usual toppings and a preparation timeline.
     *
     * @param title The name of the plan, such as "Friday pizza".
     * @param dough The dough to make.
     * @return The saved plan, including its ID. It has no dates: the user picks them in the app when they start baking.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    @AppFunctionAccessLevel(AppFunctionMetadata.ACCESS_LEVEL_SELF, isCompatEnforcementEnabled = true)
    suspend fun createAndSavePizzaPlan(title: String, dough: AppFunctionDoughRequest): AppFunctionSavedPlan = execute {
        val plan = createPlan(title, dough.toRequest())
        AppFunctionSavedPlan(planId = plan.planId, title = plan.title, dough = plan.dough.toAppFunction())
    }

    /**
     * Gets a saved plan's dough amounts and preparation steps, with their dates if the plan is being baked now.
     *
     * @param planTitleOrId The ID of the plan, its title, or part of the title.
     * @return The plan.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    @AppFunctionAccessLevel(AppFunctionMetadata.ACCESS_LEVEL_SELF, isCompatEnforcementEnabled = true)
    suspend fun getSavedPlan(planTitleOrId: String): AppFunctionPlan = execute {
        getPlan(planTitleOrId).toAppFunction { timeCalculator.toLocal(it).toJavaLocalDateTime() }
    }

    /**
     * Gets the shopping list of a saved plan and which items are already bought or prepared. The dough and staples
     * such as oil aren't on it.
     *
     * @param planTitleOrId The ID of the plan, its title, or part of the title. If several plans have the same
     *   title, the most recently changed one is used.
     * @return The checklist of the plan.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    @AppFunctionAccessLevel(AppFunctionMetadata.ACCESS_LEVEL_SELF, isCompatEnforcementEnabled = true)
    suspend fun getSavedPlanChecklist(planTitleOrId: String): AppFunctionChecklist = execute {
        getChecklist(planTitleOrId).toAppFunction()
    }

    /**
     * Marks an item on the shopping list of a plan being baked as bought or prepared, or removes the mark. Fails for a
     * saved plan that isn't being baked.
     *
     * @param planId The ID of the plan.
     * @param ingredientName The name of the ingredient in the plan's checklist, or part of it. If the same name is
     *   listed twice, both change.
     * @param checked True to mark the ingredient, false to remove the mark.
     * @return The updated checklist of the plan.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    @AppFunctionAccessLevel(AppFunctionMetadata.ACCESS_LEVEL_SELF, isCompatEnforcementEnabled = true)
    suspend fun updateIngredientChecked(planId: String, ingredientName: String, checked: Boolean): AppFunctionChecklist =
        execute { updateChecked(planId, ingredientName, checked).toAppFunction() }

    /** Leaves the main thread, where agents' calls arrive, and tells the agent what was wrong with its request. */
    private suspend fun <T> execute(block: suspend CoroutineScope.() -> T): T = try {
        withContext(Dispatchers.Default, block)
    } catch (e: IllegalArgumentException) {
        throw AppFunctionInvalidArgumentException(e.message)
    } catch (e: NoSuchElementException) {
        throw AppFunctionElementNotFoundException(e.message)
    }
}
