package io.buszi.kitchenlab.feature.recipes.recipe

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.recipe.model.ChosenSize
import io.buszi.kitchenlab.core.ui.component.ButtonIcon
import io.buszi.kitchenlab.core.ui.component.Fact
import io.buszi.kitchenlab.core.ui.component.LastResultCard
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.ic_arrow_back
import io.buszi.kitchenlab.core.ui.resources.ic_edit
import io.buszi.kitchenlab.core.ui.resources.ic_event
import io.buszi.kitchenlab.core.ui.resources.ic_sparkle
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.feature.recipes.component.RecipeHeader
import io.buszi.kitchenlab.feature.recipes.component.ShareIngredientsButton
import io.buszi.kitchenlab.feature.recipes.component.TagLabels
import io.buszi.kitchenlab.feature.recipes.component.recipeIngredients
import io.buszi.kitchenlab.feature.recipes.component.recipeSteps
import io.buszi.kitchenlab.feature.recipes.component.sampleLastResult
import io.buszi.kitchenlab.feature.recipes.component.sampleRecipe
import io.buszi.kitchenlab.feature.recipes.component.sampleTags
import io.buszi.kitchenlab.feature.recipes.look.colors
import io.buszi.kitchenlab.feature.recipes.look.look
import io.buszi.kitchenlab.feature.recipes.planning.PlanningEvent
import io.buszi.kitchenlab.feature.recipes.planning.component.PlanSheet
import io.buszi.kitchenlab.feature.recipes.recipe.model.RecipeUiState
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.gemini_change
import io.buszi.kitchenlab.feature.recipes.resources.ic_servings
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun RecipeContent(
    uiState: RecipeUiState,
    onEvent: (PlanningEvent) -> Unit,
    onEdit: () -> Unit,
    onChangeWithGemini: () -> Unit,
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
                    IconButton(onBack, IconButtonDefaults.shapes(), Modifier.testTag("btn_back")) {
                        Icon(painterResource(CoreRes.drawable.ic_arrow_back), stringResource(Res.string.recipe_back))
                    }
                },
                actions = {
                    IconButton(onEdit, IconButtonDefaults.shapes(), Modifier.testTag("btn_edit_recipe"), enabled = uiState is RecipeUiState.Ready) {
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
                item(key = "header") { Header(uiState, onPlan = { onEvent(PlanningEvent.StartPlanning) }, onChangeWithGemini) }
                uiState.lastResult?.let { last ->
                    item(key = "last_result") { LastResultCard(last, onClick = { onOpenArchived(last.id) }, Modifier.padding(top = 12.dp)) }
                }
                val original = uiState.recipe.inSize(ChosenSize())
                recipeIngredients(original, titleAction = { ShareIngredientsButton(original, Modifier.align(Alignment.Bottom)) })
                recipeSteps(uiState.recipe.stepSections)
            }
        }
    }
    PlanSheet((uiState as? RecipeUiState.Ready)?.newPlan, onEvent)
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun Header(uiState: RecipeUiState.Ready, onPlan: () -> Unit, onChangeWithGemini: () -> Unit) {
    val recipe = uiState.recipe
    val look = uiState.tags.look()
    val servings = recipe.servings.roundToInt()
    RecipeHeader(recipe.title, look, photoPath = uiState.photoPath) {
        if (recipe.description.isNotBlank()) {
            Text(recipe.description, Modifier.testTag("recipe_description"), style = MaterialTheme.typography.bodyLarge)
        }
        Fact(pluralStringResource(Res.plurals.servings, servings, servings), Res.drawable.ic_servings, testTag = "recipe_servings")
        if (uiState.tags.isNotEmpty()) TagLabels(uiState.tags, "recipe_tag")
        Button(
            onClick = onPlan,
            shapes = ButtonDefaults.shapes(),
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag("btn_plan_recipe"),
            colors = ButtonDefaults.buttonColors(containerColor = look.tone.colors.accent, contentColor = look.tone.colors.onAccent),
        ) {
            ButtonIcon(CoreRes.drawable.ic_event)
            Text(stringResource(Res.string.recipe_plan))
        }
        OutlinedButton(
            onClick = onChangeWithGemini,
            shapes = ButtonDefaults.shapes(),
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag("btn_change_with_gemini"),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = look.tone.colors.onContainer),
            border = BorderStroke(1.dp, look.tone.colors.onContainer),
        ) {
            ButtonIcon(CoreRes.drawable.ic_sparkle)
            Text(stringResource(Res.string.gemini_change))
        }
    }
}

@PreviewLightDark
@Composable
private fun RecipePreview() {
    PreviewSurface { RecipeContent(RecipeUiState.Ready(sampleRecipe, tags = sampleTags, lastResult = sampleLastResult), {}, {}, {}, {}, {}) }
}
