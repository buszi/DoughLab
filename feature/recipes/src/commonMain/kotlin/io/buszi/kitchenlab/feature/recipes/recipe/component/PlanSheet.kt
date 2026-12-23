package io.buszi.kitchenlab.feature.recipes.recipe.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.recipe.model.ChosenSize
import io.buszi.kitchenlab.core.recipe.model.RecipeUnit
import io.buszi.kitchenlab.core.ui.component.DayAndTimeSteppers
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.testing.exposeTestTags
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.feature.recipes.component.sampleRecipe
import io.buszi.kitchenlab.feature.recipes.recipe.RecipeEvent
import io.buszi.kitchenlab.feature.recipes.recipe.model.NewPlanUi
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.plan_in_past
import io.buszi.kitchenlab.feature.recipes.resources.plan_size
import io.buszi.kitchenlab.feature.recipes.resources.plan_time
import io.buszi.kitchenlab.feature.recipes.resources.plan_title
import io.buszi.kitchenlab.feature.recipes.resources.recipe_plan
import io.buszi.kitchenlab.feature.recipes.scaling.component.ScalingCard
import io.buszi.kitchenlab.feature.recipes.scaling.inSize
import kotlin.time.Instant
import org.jetbrains.compose.resources.stringResource

/** Picks how much of a recipe to make and when to eat it. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PlanSheet(plan: NewPlanUi, onEvent: (RecipeEvent) -> Unit) {
    ModalBottomSheet(
        onDismissRequest = { onEvent(RecipeEvent.DismissPlan) },
        sheetState = rememberBottomSheetState(SheetValue.Hidden, enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)),
        containerColor = MaterialTheme.colorScheme.background,
    ) {
        PlanSheetContent(plan, onEvent, Modifier.exposeTestTags())
    }
}

@Composable
private fun PlanSheetContent(plan: NewPlanUi, onEvent: (RecipeEvent) -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(start = Spacing.screenHorizontal, end = Spacing.screenHorizontal, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(stringResource(Res.string.plan_title), Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineMedium)
        Text(stringResource(Res.string.plan_size), Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium)
        ScalingCard(plan.scaled, onEvent = { onEvent(RecipeEvent.ChangeSize(it)) })
        DayAndTimeSteppers(
            title = stringResource(Res.string.plan_time),
            instant = plan.plannedFor,
            onMoveDay = { onEvent(RecipeEvent.MoveDay(it)) },
            onMoveTime = { onEvent(RecipeEvent.MoveTime(it)) },
            testTag = "stepper_plan",
        )
        if (plan.isInPast) {
            Text(
                text = stringResource(Res.string.plan_in_past),
                modifier = Modifier.testTag("plan_warning"),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.error,
            )
        }
        Button(
            onClick = { onEvent(RecipeEvent.ConfirmPlan) },
            modifier = Modifier.fillMaxWidth().heightIn(min = Spacing.minTouchTarget).testTag("btn_confirm_plan"),
            enabled = !plan.isInPast,
        ) {
            Text(stringResource(Res.string.recipe_plan))
        }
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
private fun PlanSheetInPastPreview() {
    PreviewSurface { PlanSheetContent(NewPlanUi(sampleRecipe.inSize(ChosenSize()), Instant.parse("2026-12-20T18:00:00Z"), isInPast = true), {}) }
}
