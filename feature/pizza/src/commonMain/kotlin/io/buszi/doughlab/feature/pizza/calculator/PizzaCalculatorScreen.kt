package io.buszi.doughlab.feature.pizza.calculator

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.PreviewLightDark
import io.buszi.doughlab.core.ui.preview.PreviewSurface
import io.buszi.doughlab.core.ui.resources.ic_arrow_back
import io.buszi.doughlab.feature.pizza.planner.TegliaPlannerDescriptor
import io.buszi.doughlab.feature.pizza.resources.Res
import io.buszi.doughlab.feature.pizza.resources.navigate_back
import io.buszi.doughlab.feature.pizza.resources.planner_napoletana_title
import io.buszi.doughlab.feature.pizza.resources.planner_teglia_title
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import io.buszi.doughlab.core.ui.resources.Res as CoreRes

/** Placeholder with only a title. Task 4.2 builds the calculator. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PizzaCalculatorScreen(plannerId: String, onBack: () -> Unit) {
    val title = if (plannerId == TegliaPlannerDescriptor.ID) Res.string.planner_teglia_title else Res.string.planner_napoletana_title
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(title), Modifier.testTag("calculator_title")) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("btn_back")) {
                        Icon(painterResource(CoreRes.drawable.ic_arrow_back), stringResource(Res.string.navigate_back))
                    }
                },
            )
        },
        content = {},
    )
}

@PreviewLightDark
@Composable
private fun PizzaCalculatorScreenPreview() {
    PreviewSurface { PizzaCalculatorScreen(TegliaPlannerDescriptor.ID, onBack = {}) }
}
