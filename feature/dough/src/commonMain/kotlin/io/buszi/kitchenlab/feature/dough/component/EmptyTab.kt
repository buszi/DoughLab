package io.buszi.kitchenlab.feature.dough.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.PreviewLightDark
import io.buszi.kitchenlab.core.ui.component.EmptyState
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.ic_bookmark
import io.buszi.kitchenlab.core.ui.resources.ic_search
import io.buszi.kitchenlab.feature.dough.model.DoughHomeTab
import io.buszi.kitchenlab.feature.dough.model.DoughHomeUiState
import io.buszi.kitchenlab.feature.dough.resources.Res
import io.buszi.kitchenlab.feature.dough.resources.dough_baking_empty
import io.buszi.kitchenlab.feature.dough.resources.dough_baking_empty_hint
import io.buszi.kitchenlab.feature.dough.resources.dough_no_results
import io.buszi.kitchenlab.feature.dough.resources.dough_no_results_hint
import io.buszi.kitchenlab.feature.dough.resources.dough_results_in_other_tabs
import io.buszi.kitchenlab.feature.dough.resources.dough_saved_plans_empty
import io.buszi.kitchenlab.feature.dough.resources.dough_saved_plans_empty_hint
import io.buszi.kitchenlab.feature.dough.resources.ic_oven
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

/** Explains why [tab] has nothing in it. */
@Composable
internal fun EmptyTab(tab: DoughHomeTab, uiState: DoughHomeUiState, modifier: Modifier = Modifier) {
    when {
        uiState.isFiltered -> EmptyState(
            icon = painterResource(CoreRes.drawable.ic_search),
            title = stringResource(Res.string.dough_no_results),
            modifier = modifier.testTag(if (uiState.hasMatchesOutside(tab)) "home_results_in_other_tabs" else "home_no_results"),
            hint = stringResource(
                if (uiState.hasMatchesOutside(tab)) Res.string.dough_results_in_other_tabs else Res.string.dough_no_results_hint,
            ),
        )
        tab == DoughHomeTab.BAKING -> EmptyState(
            icon = painterResource(Res.drawable.ic_oven),
            title = stringResource(Res.string.dough_baking_empty),
            modifier = modifier.testTag("home_baking_empty"),
            hint = stringResource(Res.string.dough_baking_empty_hint),
        )
        tab == DoughHomeTab.PLANS -> EmptyState(
            icon = painterResource(CoreRes.drawable.ic_bookmark),
            title = stringResource(Res.string.dough_saved_plans_empty),
            modifier = modifier.testTag("home_saved_plans_empty"),
            hint = stringResource(Res.string.dough_saved_plans_empty_hint),
        )
    }
}

@PreviewLightDark
@Composable
private fun NothingBakingPreview() {
    PreviewSurface { EmptyTab(DoughHomeTab.BAKING, DoughHomeUiState()) }
}

@PreviewLightDark
@Composable
private fun NoPlansPreview() {
    PreviewSurface { EmptyTab(DoughHomeTab.PLANS, DoughHomeUiState()) }
}

@PreviewLightDark
@Composable
private fun NoResultsPreview() {
    PreviewSurface { EmptyTab(DoughHomeTab.CREATE, DoughHomeUiState(isFiltered = true)) }
}
