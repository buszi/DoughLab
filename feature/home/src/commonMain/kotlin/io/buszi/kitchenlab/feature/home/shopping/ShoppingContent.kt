package io.buszi.kitchenlab.feature.home.shopping

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.model.planner.PlannerCategory
import io.buszi.kitchenlab.core.ui.component.EmptyState
import io.buszi.kitchenlab.core.ui.component.IngredientRow
import io.buszi.kitchenlab.core.ui.component.LazyListSegment
import io.buszi.kitchenlab.core.ui.component.ShapeIcon
import io.buszi.kitchenlab.core.ui.component.ShareListButton
import io.buszi.kitchenlab.core.ui.component.itemMotion
import io.buszi.kitchenlab.core.ui.format.rememberDateFormat
import io.buszi.kitchenlab.core.ui.home.HomeIngredientTexts
import io.buszi.kitchenlab.core.ui.home.HomeIngredientUi
import io.buszi.kitchenlab.core.ui.home.HomeShoppingUi
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.ic_arrow_back
import io.buszi.kitchenlab.core.ui.resources.ic_check
import io.buszi.kitchenlab.core.ui.resources.ic_cheese
import io.buszi.kitchenlab.core.ui.share.listLine
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.core.ui.theme.tabular
import io.buszi.kitchenlab.feature.home.component.PreviewLook
import io.buszi.kitchenlab.feature.home.component.previewNow
import io.buszi.kitchenlab.feature.home.resources.Res
import io.buszi.kitchenlab.feature.home.resources.shopping_back
import io.buszi.kitchenlab.feature.home.resources.shopping_done
import io.buszi.kitchenlab.feature.home.resources.shopping_done_hint
import io.buszi.kitchenlab.feature.home.resources.shopping_for
import io.buszi.kitchenlab.feature.home.resources.shopping_title
import io.buszi.kitchenlab.feature.home.shopping.model.ShoppingUiState
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

/** What is still needed for everything that is planned, by bake and recipe. */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun ShoppingContent(
    uiState: ShoppingUiState,
    onCheckedChange: (itemId: String, ingredientId: String, isChecked: Boolean) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val title = stringResource(Res.string.shopping_title)
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(title, maxLines = 1) },
                navigationIcon = {
                    IconButton(onBack, IconButtonDefaults.shapes(), Modifier.testTag("btn_back")) {
                        Icon(painterResource(CoreRes.drawable.ic_arrow_back), stringResource(Res.string.shopping_back))
                    }
                },
                actions = { ShareListButton(title, shoppingLines(uiState.groups)) },
            )
        },
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { insets ->
        when {
            uiState.isLoading -> Unit
            uiState.groups.isEmpty() -> EmptyState(
                icon = painterResource(CoreRes.drawable.ic_check),
                title = stringResource(Res.string.shopping_done),
                modifier = Modifier.padding(insets).testTag("shopping_done"),
                hint = stringResource(Res.string.shopping_done_hint),
            )
            else -> Groups(uiState.groups, onCheckedChange, insets)
        }
    }
}

@Composable
private fun Groups(groups: List<HomeShoppingUi>, onCheckedChange: (String, String, Boolean) -> Unit, insets: PaddingValues) {
    val direction = LocalLayoutDirection.current
    Box(Modifier.fillMaxSize().padding(top = insets.calculateTopPadding()), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth().testTag("shopping_list"),
            contentPadding = PaddingValues(
                start = insets.calculateStartPadding(direction) + Spacing.screenHorizontal,
                end = insets.calculateEndPadding(direction) + Spacing.screenHorizontal,
                bottom = insets.calculateBottomPadding() + 16.dp,
            ),
        ) {
            var count = 0
            for (group in groups) {
                val first = count
                count += group.ingredients.size
                item(key = group.itemId) { GroupTitle(group, itemMotion()) }
                itemsIndexed(group.ingredients, key = { _, item -> "${group.itemId}/${item.id}" }) { index, item ->
                    LazyListSegment(index, group.ingredients.size, isDone = item.isChecked) {
                        IngredientRow(
                            name = item.name,
                            amount = item.texts.amount,
                            checked = item.isChecked,
                            onCheckedChange = { onCheckedChange(group.itemId, item.id, it) },
                            modifier = Modifier.testTag("shopping_item_${first + index}"),
                            supportingText = item.texts.note.ifEmpty { null },
                            icon = item.icon,
                            contentPadding = PaddingValues(horizontal = Spacing.cardPadding, vertical = 8.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GroupTitle(group: HomeShoppingUi, modifier: Modifier = Modifier) {
    val dates = rememberDateFormat()
    val colors = group.look.colors
    Row(
        modifier = modifier.padding(top = 20.dp, bottom = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        group.look.icon?.let { ShapeIcon(painterResource(it), colors.accent, colors.onAccent, size = 40.dp, shape = group.look.shape, photoPath = group.photoPath) }
        Column {
            Text(group.title, Modifier.testTag("shopping_group").semantics { heading() }, style = MaterialTheme.typography.titleMedium)
            Text(
                text = stringResource(Res.string.shopping_for, dates.day(group.at), dates.time(group.at)),
                style = MaterialTheme.typography.bodyMedium.tabular(),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** What is still to buy. The headings are left out, since they would become items. */
@Composable
private fun shoppingLines(groups: List<HomeShoppingUi>): List<String> =
    groups.flatMap { it.ingredients }.filterNot { it.isChecked }.map { listLine(it.name, it.texts.amount, it.texts.note) }

private data class PreviewTexts(private val text: String, private val hint: String = "") : HomeIngredientTexts {
    override val amount: String
        @Composable get() = text
    override val note: String
        @Composable get() = hint
}

@PreviewLightDark
@Composable
private fun ShoppingPreview() {
    val cheese = HomeIngredientUi("1", "Mozzarella", isChecked = false, PreviewTexts("320 g"), CoreRes.drawable.ic_cheese)
    val garlic = HomeIngredientUi("2", "Garlic", isChecked = false, PreviewTexts("6 cloves", "finely sliced"))
    val groups = listOf(
        HomeShoppingUi("1", "Friday Napoletana", previewNow, PreviewLook(PlannerCategory.PIZZA), listOf(cheese, cheese.copy(id = "2", name = "Ham", isChecked = true))),
        HomeShoppingUi("2", "Barley with squash", previewNow, PreviewLook(PlannerCategory.PASTA), listOf(garlic)),
    )
    PreviewSurface { ShoppingContent(ShoppingUiState(isLoading = false, groups), { _, _, _ -> }, {}) }
}

@PreviewLightDark
@Composable
private fun NothingToBuyPreview() {
    PreviewSurface { ShoppingContent(ShoppingUiState(isLoading = false), { _, _, _ -> }, {}) }
}
