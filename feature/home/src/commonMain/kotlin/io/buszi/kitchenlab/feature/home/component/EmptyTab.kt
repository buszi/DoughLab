package io.buszi.kitchenlab.feature.home.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.PreviewLightDark
import io.buszi.kitchenlab.core.ui.component.EmptyState
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.ic_search
import io.buszi.kitchenlab.feature.home.model.HomeTab
import io.buszi.kitchenlab.feature.home.model.HomeUiState
import io.buszi.kitchenlab.feature.home.resources.Res
import io.buszi.kitchenlab.feature.home.resources.home_baking_empty
import io.buszi.kitchenlab.feature.home.resources.home_baking_empty_hint
import io.buszi.kitchenlab.feature.home.resources.home_no_results
import io.buszi.kitchenlab.feature.home.resources.home_no_results_hint
import io.buszi.kitchenlab.feature.home.resources.home_results_in_other_tabs
import io.buszi.kitchenlab.feature.home.resources.home_saved_plans_empty
import io.buszi.kitchenlab.feature.home.resources.home_saved_plans_empty_hint
import io.buszi.kitchenlab.feature.home.resources.ic_bookmark
import io.buszi.kitchenlab.feature.home.resources.ic_oven
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

/** Explains why the selected tab has nothing in it. */
@Composable
internal fun EmptyTab(uiState: HomeUiState, modifier: Modifier = Modifier) {
    when {
        uiState.isFiltered -> EmptyState(
            icon = painterResource(CoreRes.drawable.ic_search),
            title = stringResource(Res.string.home_no_results),
            modifier = modifier.testTag(if (uiState.hasMatchesInOtherTabs) "home_results_in_other_tabs" else "home_no_results"),
            hint = stringResource(
                if (uiState.hasMatchesInOtherTabs) Res.string.home_results_in_other_tabs else Res.string.home_no_results_hint,
            ),
        )
        uiState.selectedTab == HomeTab.BAKING -> EmptyState(
            icon = painterResource(Res.drawable.ic_oven),
            title = stringResource(Res.string.home_baking_empty),
            modifier = modifier.testTag("home_baking_empty"),
            hint = stringResource(Res.string.home_baking_empty_hint),
        )
        uiState.selectedTab == HomeTab.PLANS -> EmptyState(
            icon = painterResource(Res.drawable.ic_bookmark),
            title = stringResource(Res.string.home_saved_plans_empty),
            modifier = modifier.testTag("home_saved_plans_empty"),
            hint = stringResource(Res.string.home_saved_plans_empty_hint),
        )
    }
}

@PreviewLightDark
@Composable
private fun NothingBakingPreview() {
    PreviewSurface { EmptyTab(HomeUiState(selectedTab = HomeTab.BAKING)) }
}

@PreviewLightDark
@Composable
private fun NoPlansPreview() {
    PreviewSurface { EmptyTab(HomeUiState(selectedTab = HomeTab.PLANS)) }
}

@PreviewLightDark
@Composable
private fun NoResultsPreview() {
    PreviewSurface { EmptyTab(HomeUiState(isFiltered = true)) }
}
