package io.buszi.kitchenlab.feature.recipes.planning.component

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import io.buszi.kitchenlab.core.recipe.model.ChosenSize
import io.buszi.kitchenlab.core.recipe.model.RecipeUnit
import io.buszi.kitchenlab.core.ui.component.ChangedSinceCard
import io.buszi.kitchenlab.core.ui.component.DayAndTimeSteppers
import io.buszi.kitchenlab.core.ui.component.KitchenLabSheet
import io.buszi.kitchenlab.core.ui.component.SheetButton
import io.buszi.kitchenlab.core.ui.component.SheetContent
import io.buszi.kitchenlab.core.ui.component.Unfold
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.ic_event
import io.buszi.kitchenlab.feature.recipes.component.sampleRecipe
import io.buszi.kitchenlab.feature.recipes.planning.PlanningEvent
import io.buszi.kitchenlab.feature.recipes.planning.model.NewPlanUi
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.cook_again
import io.buszi.kitchenlab.feature.recipes.resources.plan_in_past
import io.buszi.kitchenlab.feature.recipes.resources.plan_size
import io.buszi.kitchenlab.feature.recipes.resources.plan_time
import io.buszi.kitchenlab.feature.recipes.resources.plan_title
import io.buszi.kitchenlab.feature.recipes.resources.recipe_changed_since
import io.buszi.kitchenlab.feature.recipes.resources.recipe_plan
import io.buszi.kitchenlab.feature.recipes.scaling.component.ScalingCard
import io.buszi.kitchenlab.feature.recipes.scaling.inSize
import kotlin.time.Instant
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

/**
 * Picks how much of a recipe to make and when to eat it.
 *
 * @param plan null closes it.
 * @param isAgain whether it makes something from the archive again.
 * @param onOpenRecipe opens today's version of the recipe. Null unless it was changed since then.
 */
@Composable
internal fun PlanSheet(plan: NewPlanUi?, onEvent: (PlanningEvent) -> Unit, isAgain: Boolean = false, onOpenRecipe: (() -> Unit)? = null) {
    KitchenLabSheet(plan, onDismiss = { onEvent(PlanningEvent.DismissPlan) }) {
        PlanSheetContent(it, onEvent, isAgain, onOpenRecipe)
    }
}

@Composable
private fun PlanSheetContent(plan: NewPlanUi, onEvent: (PlanningEvent) -> Unit, isAgain: Boolean = false, onOpenRecipe: (() -> Unit)? = null) {
    SheetContent(
        icon = painterResource(CoreRes.drawable.ic_event),
        title = stringResource(if (isAgain) Res.string.cook_again else Res.string.plan_title),
    ) {
        if (onOpenRecipe != null) ChangedSinceCard(stringResource(Res.string.recipe_changed_since), onOpenRecipe)
        Text(stringResource(Res.string.plan_size), Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium)
        ScalingCard(plan.scaled, onEvent = { onEvent(PlanningEvent.ChangeSize(it)) })
        DayAndTimeSteppers(
            title = stringResource(Res.string.plan_time),
            instant = plan.plannedFor,
            onMoveDay = { onEvent(PlanningEvent.MoveDay(it)) },
            onMoveTime = { onEvent(PlanningEvent.MoveTime(it)) },
            testTag = "stepper_plan",
        )
        Unfold(plan.isInPast) {
            Text(
                text = stringResource(Res.string.plan_in_past),
                modifier = Modifier.testTag("plan_warning"),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.error,
            )
        }
        SheetButton(
            text = stringResource(Res.string.recipe_plan),
            onClick = { onEvent(PlanningEvent.ConfirmPlan) },
            testTag = "btn_confirm_plan",
            enabled = !plan.isInPast,
        )
    }
}

@PreviewLightDark
@Composable
private fun PlanSheetPreview() {
    val scaled = sampleRecipe.inSize(ChosenSize(800.0, "1", RecipeUnit.GRAM))
    PreviewSurface { PlanSheetContent(NewPlanUi(scaled, Instant.parse("2026-12-26T18:00:00Z"), isInPast = false), {}) }
}

@PreviewLightDark
@Composable
private fun CookAgainSheetPreview() {
    val scaled = sampleRecipe.inSize(ChosenSize(800.0, "1", RecipeUnit.GRAM))
    PreviewSurface { PlanSheetContent(NewPlanUi(scaled, Instant.parse("2026-12-26T18:00:00Z"), isInPast = false), {}, isAgain = true, onOpenRecipe = {}) }
}

@PreviewLightDark
@Composable
private fun PlanSheetInPastPreview() {
    PreviewSurface { PlanSheetContent(NewPlanUi(sampleRecipe.inSize(ChosenSize()), Instant.parse("2026-12-20T18:00:00Z"), isInPast = true), {}) }
}
