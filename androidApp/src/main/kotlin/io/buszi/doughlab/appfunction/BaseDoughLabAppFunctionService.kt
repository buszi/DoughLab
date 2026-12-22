package io.buszi.doughlab.appfunction

import androidx.appfunctions.AppFunctionAccessLevel
import androidx.appfunctions.AppFunctionDeclaration
import androidx.appfunctions.AppFunctionElementNotFoundException
import androidx.appfunctions.AppFunctionInvalidArgumentException
import androidx.appfunctions.AppFunctionService
import androidx.appfunctions.AppFunctionServiceEntryPoint
import androidx.appfunctions.ExperimentalAppFunctionsApi
import androidx.appfunctions.metadata.AppFunctionMetadata
import io.buszi.doughlab.appfunction.model.AppFunctionChecklist
import io.buszi.doughlab.appfunction.model.AppFunctionDoughCalculation
import io.buszi.doughlab.appfunction.model.AppFunctionDoughRequest
import io.buszi.doughlab.appfunction.model.AppFunctionPlan
import io.buszi.doughlab.appfunction.model.AppFunctionPlannerSummary
import io.buszi.doughlab.appfunction.model.AppFunctionSavedPlan
import io.buszi.doughlab.appfunction.model.toAppFunction
import io.buszi.doughlab.appfunction.model.toRequest
import io.buszi.doughlab.core.ai.usecase.CalculatePizzaDoughUseCase
import io.buszi.doughlab.core.ai.usecase.CreateAndSavePizzaPlanUseCase
import io.buszi.doughlab.core.ai.usecase.GetSavedPlanChecklistUseCase
import io.buszi.doughlab.core.ai.usecase.GetSavedPlanUseCase
import io.buszi.doughlab.core.ai.usecase.ListPlannersUseCase
import io.buszi.doughlab.core.ai.usecase.UpdateIngredientCheckedUseCase
import io.buszi.doughlab.core.model.time.TimeCalculator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.datetime.toJavaLocalDateTime
import kotlinx.datetime.toKotlinLocalDateTime
import org.koin.android.ext.android.inject
import java.time.LocalDateTime

/**
 * What the in-app assistant can do. The compiler generates `DoughLabAppFunctionService` from it, and the
 * model reads the KDoc of everything annotated here. Other apps can't call these functions.
 */
@OptIn(ExperimentalAppFunctionsApi::class)
@AppFunctionServiceEntryPoint(
    serviceName = "DoughLabAppFunctionService",
    appFunctionXmlFileName = "doughlab_app_functions",
)
abstract class BaseDoughLabAppFunctionService : AppFunctionService() {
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
     * @param bakeAt When to bake, in the phone's time zone. Must be in the future. If null, the first 19:00 that
     *   leaves enough time to prepare.
     * @return The saved plan, including its ID and when to start.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    @AppFunctionAccessLevel(AppFunctionMetadata.ACCESS_LEVEL_SELF, isCompatEnforcementEnabled = true)
    suspend fun createAndSavePizzaPlan(
        title: String,
        dough: AppFunctionDoughRequest,
        bakeAt: LocalDateTime? = null,
    ): AppFunctionSavedPlan = execute {
        val plan = createPlan(title, dough.toRequest(), bakeAt?.let { timeCalculator.toInstant(it.toKotlinLocalDateTime()) })
        AppFunctionSavedPlan(
            planId = plan.planId,
            title = plan.title,
            startAt = timeCalculator.toLocal(plan.startAt).toJavaLocalDateTime(),
            bakeAt = timeCalculator.toLocal(plan.bakeAt).toJavaLocalDateTime(),
            dough = plan.dough.toAppFunction(),
        )
    }

    /**
     * Gets a saved plan's dough amounts, its bake time and when each preparation step starts.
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
     * Gets the ingredients of a saved plan and which of them are already bought or prepared.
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
     * Marks an ingredient of a saved plan as bought or prepared, or removes the mark.
     *
     * @param planId The ID of the plan.
     * @param ingredientName The name of the ingredient in the plan's checklist, or part of it. If the same name is
     *   listed twice, such as oil for the dough and for the topping, both change.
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
