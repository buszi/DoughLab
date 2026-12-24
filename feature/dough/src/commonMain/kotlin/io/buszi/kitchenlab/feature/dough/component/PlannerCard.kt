package io.buszi.kitchenlab.feature.dough.component

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.model.planner.PlannerCategory
import io.buszi.kitchenlab.core.ui.component.ShapeIcon
import io.buszi.kitchenlab.core.ui.component.pressShape
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.Res
import io.buszi.kitchenlab.core.ui.resources.ic_flour
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.core.ui.theme.colors
import io.buszi.kitchenlab.core.ui.theme.shape
import io.buszi.kitchenlab.core.ui.theme.tabular
import io.buszi.kitchenlab.feature.dough.DoughHomeRoute
import io.buszi.kitchenlab.feature.dough.model.PlannerCardUi
import org.jetbrains.compose.resources.painterResource

@Composable
internal fun PlannerCard(planner: PlannerCardUi, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = planner.category.colors
    val interactions = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = pressShape(interactions),
        color = colors.container,
        contentColor = colors.onContainer,
        interactionSource = interactions,
    ) {
        Column(
            modifier = Modifier.heightIn(min = 208.dp).padding(Spacing.cardPadding),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            ShapeIcon(painterResource(planner.icon), colors.accent, colors.onAccent, size = 72.dp, shape = planner.category.shape)
            Spacer(Modifier.weight(1f, fill = false).heightIn(min = 12.dp))
            Text(planner.title, style = MaterialTheme.typography.titleLarge)
            Text(planner.subtitle, style = MaterialTheme.typography.bodyMedium.tabular())
        }
    }
}

@PreviewLightDark
@Composable
private fun PlannerCardPreview() {
    PreviewSurface {
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            for (category in listOf(PlannerCategory.PIZZA, PlannerCategory.FOCACCIA)) {
                PlannerCard(PlannerCardUi("1", "Pizza Napoletana", "55–75% hydr.", Res.drawable.ic_flour, DoughHomeRoute, category), onClick = {}, Modifier.weight(1f))
            }
        }
    }
}
