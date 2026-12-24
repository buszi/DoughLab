package io.buszi.kitchenlab.feature.recipes.recipe

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.recipe.model.ChosenSize
import io.buszi.kitchenlab.core.ui.component.LastResultCard
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.ic_arrow_back
import io.buszi.kitchenlab.core.ui.resources.ic_edit
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.core.ui.theme.tabular
import io.buszi.kitchenlab.feature.recipes.component.ShareIngredientsButton
import io.buszi.kitchenlab.feature.recipes.component.TagLabels
import io.buszi.kitchenlab.feature.recipes.component.recipeIngredients
import io.buszi.kitchenlab.feature.recipes.component.recipeSteps
import io.buszi.kitchenlab.feature.recipes.component.sampleLastResult
import io.buszi.kitchenlab.feature.recipes.component.sampleRecipe
import io.buszi.kitchenlab.feature.recipes.component.sampleTags
import io.buszi.kitchenlab.feature.recipes.recipe.component.PlanSheet
import io.buszi.kitchenlab.feature.recipes.recipe.model.RecipeUiState
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.recipe_back
import io.buszi.kitchenlab.feature.recipes.resources.recipe_edit
import io.buszi.kitchenlab.feature.recipes.resources.recipe_plan
import io.buszi.kitchenlab.feature.recipes.resources.servings
import io.buszi.kitchenlab.feature.recipes.scaling.inSize
import kotlin.math.roundToInt
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun RecipeContent(
    uiState: RecipeUiState,
    onEvent: (RecipeEvent) -> Unit,
    onEdit: () -> Unit,
    onOpenArchived: (plannedRecipeId: String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(onBack, Modifier.testTag("btn_back")) {
                        Icon(painterResource(CoreRes.drawable.ic_arrow_back), stringResource(Res.string.recipe_back))
                    }
                },
                actions = {
                    IconButton(onEdit, Modifier.testTag("btn_edit_recipe"), enabled = uiState is RecipeUiState.Ready) {
                        Icon(painterResource(CoreRes.drawable.ic_edit), stringResource(Res.string.recipe_edit))
                    }
                },
            )
        },
    ) { insets ->
        if (uiState !is RecipeUiState.Ready) return@Scaffold
        Box(Modifier.fillMaxSize().padding(top = insets.calculateTopPadding()).consumeWindowInsets(insets), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.widthIn(max = 640.dp).fillMaxSize().testTag("recipe_content"),
                contentPadding = PaddingValues(
                    start = Spacing.screenHorizontal,
                    end = Spacing.screenHorizontal,
                    bottom = insets.calculateBottomPadding() + 32.dp,
                ),
            ) {
                item(key = "title") {
                    Text(
                        text = uiState.recipe.title,
                        modifier = Modifier.padding(bottom = 4.dp).semantics { heading() }.testTag("recipe_heading"),
                        style = MaterialTheme.typography.headlineMedium,
                    )
                    if (uiState.recipe.description.isNotBlank()) {
                        Text(
                            text = uiState.recipe.description,
                            modifier = Modifier.padding(bottom = 8.dp).testTag("recipe_description"),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    }
                    if (uiState.tags.isNotEmpty()) TagLabels(uiState.tags, "recipe_tag", Modifier.padding(bottom = 12.dp))
                }
                item(key = "plan") { PlanCard(uiState.recipe.servings, onPlan = { onEvent(RecipeEvent.StartPlanning) }) }
                uiState.lastResult?.let { last ->
                    item(key = "last_result") { LastResultCard(last, onClick = { onOpenArchived(last.id) }, Modifier.padding(top = 16.dp)) }
                }
                val original = uiState.recipe.inSize(ChosenSize())
                recipeIngredients(original, titleAction = { ShareIngredientsButton(original, Modifier.align(Alignment.Bottom)) })
                recipeSteps(uiState.recipe.stepSections)
            }
        }
    }
    (uiState as? RecipeUiState.Ready)?.newPlan?.let { PlanSheet(it, onEvent) }
}

@Composable
private fun PlanCard(servings: Double, onPlan: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        val count = servings.roundToInt()
        Text(
            text = pluralStringResource(Res.plurals.servings, count, count),
            modifier = Modifier.testTag("recipe_servings"),
            style = MaterialTheme.typography.bodyLarge.tabular(),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Button(onPlan, Modifier.fillMaxWidth().heightIn(min = Spacing.minTouchTarget).testTag("btn_plan_recipe")) {
            Text(stringResource(Res.string.recipe_plan))
        }
    }
}

@PreviewLightDark
@Composable
private fun RecipePreview() {
    PreviewSurface { RecipeContent(RecipeUiState.Ready(sampleRecipe, tags = sampleTags, lastResult = sampleLastResult), {}, {}, {}, {}) }
}
