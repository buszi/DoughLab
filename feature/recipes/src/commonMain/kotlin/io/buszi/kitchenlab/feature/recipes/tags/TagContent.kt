package io.buszi.kitchenlab.feature.recipes.tags

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.ai.tagging.TagCheckMethod
import io.buszi.kitchenlab.core.database.repository.RecipeTag
import io.buszi.kitchenlab.core.recipe.model.BuiltInTag
import io.buszi.kitchenlab.core.ui.component.LazyListSegment
import io.buszi.kitchenlab.core.ui.component.RoundedCheckbox
import io.buszi.kitchenlab.core.ui.component.itemMotion
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.ic_arrow_back
import io.buszi.kitchenlab.core.ui.resources.ic_delete
import io.buszi.kitchenlab.core.ui.resources.ic_edit
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.feature.recipes.component.PartTitle
import io.buszi.kitchenlab.feature.recipes.format.builtInTagNames
import io.buszi.kitchenlab.feature.recipes.format.tagName
import io.buszi.kitchenlab.feature.recipes.look.colors
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.editor_save
import io.buszi.kitchenlab.feature.recipes.resources.recipe_back
import io.buszi.kitchenlab.feature.recipes.resources.tag_choose_recipes
import io.buszi.kitchenlab.feature.recipes.resources.tag_delete
import io.buszi.kitchenlab.feature.recipes.resources.tag_fit_fits
import io.buszi.kitchenlab.feature.recipes.resources.tag_fit_has_tag
import io.buszi.kitchenlab.feature.recipes.resources.tag_fit_maybe
import io.buszi.kitchenlab.feature.recipes.resources.tag_fit_other
import io.buszi.kitchenlab.feature.recipes.resources.tag_no_recipes
import io.buszi.kitchenlab.feature.recipes.resources.tag_rename
import io.buszi.kitchenlab.feature.recipes.tags.component.DeleteTagDialog
import io.buszi.kitchenlab.feature.recipes.tags.component.TagCheckCard
import io.buszi.kitchenlab.feature.recipes.tags.component.TagNameDialog
import io.buszi.kitchenlab.feature.recipes.tags.model.TagFit
import io.buszi.kitchenlab.feature.recipes.tags.model.TagRecipeUi
import io.buszi.kitchenlab.feature.recipes.tags.model.TagUiState
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun TagContent(uiState: TagUiState, onEvent: (TagEvent) -> Unit, onBack: () -> Unit, modifier: Modifier = Modifier) {
    var isRenaming by rememberSaveable { mutableStateOf(false) }
    var isDeleting by rememberSaveable { mutableStateOf(false) }
    val ready = uiState as? TagUiState.Ready
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    ready?.let { Text(tagName(it.tag), Modifier.testTag("tag_heading"), maxLines = 1, overflow = TextOverflow.Ellipsis) }
                },
                navigationIcon = {
                    IconButton(onBack, IconButtonDefaults.shapes(), Modifier.testTag("btn_back")) {
                        Icon(painterResource(CoreRes.drawable.ic_arrow_back), stringResource(Res.string.recipe_back))
                    }
                },
                actions = {
                    if (ready?.tag is RecipeTag.Own) {
                        IconButton({ isRenaming = true }, IconButtonDefaults.shapes(), Modifier.testTag("btn_rename_tag")) {
                            Icon(painterResource(CoreRes.drawable.ic_edit), stringResource(Res.string.tag_rename))
                        }
                        IconButton({ isDeleting = true }, IconButtonDefaults.shapes(), Modifier.testTag("btn_delete_tag")) {
                            Icon(painterResource(CoreRes.drawable.ic_delete), stringResource(Res.string.tag_delete))
                        }
                    }
                    Button(
                        onClick = { onEvent(TagEvent.Save) },
                        shapes = ButtonDefaults.shapes(),
                        modifier = Modifier.padding(end = 12.dp).testTag("btn_save_tag"),
                        enabled = ready?.hasChanges == true,
                    ) {
                        Text(stringResource(Res.string.editor_save))
                    }
                },
            )
        },
    ) { insets ->
        if (ready == null) return@Scaffold
        Box(Modifier.fillMaxSize().padding(top = insets.calculateTopPadding()).consumeWindowInsets(insets), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.widthIn(max = 640.dp).fillMaxSize().testTag("tag_recipes"),
                contentPadding = PaddingValues(
                    start = Spacing.screenHorizontal,
                    end = Spacing.screenHorizontal,
                    bottom = insets.calculateBottomPadding() + 32.dp,
                ),
            ) {
                item(key = "hint") {
                    Text(
                        text = stringResource(if (ready.recipes.isEmpty()) Res.string.tag_no_recipes else Res.string.tag_choose_recipes),
                        modifier = Modifier.padding(bottom = 8.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (ready.recipes.isNotEmpty()) {
                    item(key = "check") {
                        TagCheckCard(ready.check, ready.method, { onEvent(TagEvent.Check) }, { onEvent(TagEvent.CancelCheck) }, Modifier.padding(bottom = 12.dp))
                    }
                }
                var first = 0
                for ((fit, recipes) in ready.recipes.groupBy { it.fit }) {
                    if (fit != null) item(key = fit.name) { PartTitle(fitName(fit), itemMotion()) }
                    val start = first
                    itemsIndexed(recipes, key = { _, recipe -> recipe.id }) { index, recipe ->
                        LazyListSegment(index, recipes.size, isDone = recipe.isChosen) {
                            RecipeRow(recipe, { onEvent(TagEvent.ChooseRecipe(recipe.id, it)) }, Modifier.testTag("tag_recipe_${start + index}"))
                        }
                    }
                    first += recipes.size
                }
            }
        }
    }
    val tag = ready?.tag as? RecipeTag.Own ?: return
    val tagNames = builtInTagNames()
    if (isRenaming) {
        TagNameDialog(
            title = stringResource(Res.string.tag_rename),
            initial = tag.name,
            isTaken = { ready.allTags.hasName(it, tagNames, exceptId = tag.id) },
            onSave = {
                isRenaming = false
                onEvent(TagEvent.Rename(it, tagNames))
            },
            onDismiss = { isRenaming = false },
        )
    }
    if (isDeleting) {
        DeleteTagDialog(
            name = tag.name,
            onDelete = {
                isDeleting = false
                onEvent(TagEvent.Delete)
            },
            onDismiss = { isDeleting = false },
        )
    }
}

@Composable
private fun fitName(fit: TagFit): String = stringResource(
    when (fit) {
        TagFit.FITS -> Res.string.tag_fit_fits
        TagFit.MAYBE -> Res.string.tag_fit_maybe
        TagFit.HAS_TAG -> Res.string.tag_fit_has_tag
        TagFit.OTHER -> Res.string.tag_fit_other
    },
)

@Composable
private fun RecipeRow(recipe: TagRecipeUi, onChange: (isChosen: Boolean) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .toggleable(value = recipe.isChosen, role = Role.Checkbox, onValueChange = onChange)
            .heightIn(min = 56.dp)
            .padding(horizontal = Spacing.cardPadding, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RoundedCheckbox(recipe.isChosen)
        Text(recipe.title, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
        Icon(painterResource(recipe.look.icon), contentDescription = null, tint = recipe.look.tone.colors.accent)
    }
}

@PreviewLightDark
@Composable
private fun OwnTagPreview() {
    val recipes = listOf(TagRecipeUi("1", "Barley with squash", isChosen = true), TagRecipeUi("2", "Tomato soup", isChosen = false))
    PreviewSurface { TagContent(TagUiState.Ready(RecipeTag.Own("1", "For work"), recipes, emptyList(), hasChanges = true), {}, {}) }
}

@PreviewLightDark
@Composable
private fun CheckedTagPreview() {
    val recipes = TagFit.entries.map { TagRecipeUi(it.name, "Barley with squash", isChosen = it == TagFit.FITS || it == TagFit.HAS_TAG, fit = it) }
    PreviewSurface { TagContent(TagUiState.Ready(RecipeTag.Own("1", "For work"), recipes, emptyList(), method = TagCheckMethod.AI), {}, {}) }
}

@PreviewLightDark
@Composable
private fun BuiltInTagWithoutRecipesPreview() {
    PreviewSurface { TagContent(TagUiState.Ready(RecipeTag.BuiltIn(BuiltInTag.SOUP), emptyList(), emptyList()), {}, {}) }
}
