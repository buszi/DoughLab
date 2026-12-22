package io.buszi.doughlab.feature.pizza.assistant

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.doughlab.core.ai.assistant.AssistantAction
import io.buszi.doughlab.core.ui.preview.PreviewSurface
import io.buszi.doughlab.core.ui.theme.Spacing
import io.buszi.doughlab.feature.pizza.resources.Res
import io.buszi.doughlab.feature.pizza.resources.assistant_action_allow
import io.buszi.doughlab.feature.pizza.resources.assistant_action_check
import io.buszi.doughlab.feature.pizza.resources.assistant_action_refuse
import io.buszi.doughlab.feature.pizza.resources.assistant_action_save
import io.buszi.doughlab.feature.pizza.resources.assistant_action_uncheck
import org.jetbrains.compose.resources.stringResource

/** Asks the user whether the assistant may change something. */
@Composable
internal fun AssistantActionCard(action: AssistantAction, onConfirm: (isConfirmed: Boolean) -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().testTag("assistant_action"),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
    ) {
        Column(Modifier.padding(Spacing.cardPadding), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = when (action) {
                    is AssistantAction.SavePlan -> stringResource(Res.string.assistant_action_save, action.title)
                    is AssistantAction.CheckIngredient -> stringResource(
                        if (action.checked) Res.string.assistant_action_check else Res.string.assistant_action_uncheck,
                        action.name,
                    )
                },
                modifier = Modifier.testTag("assistant_action_text"),
            )
            Row(Modifier.align(Alignment.End), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(
                    onClick = { onConfirm(false) },
                    modifier = Modifier.heightIn(min = Spacing.minTouchTarget).testTag("btn_assistant_refuse"),
                ) {
                    Text(stringResource(Res.string.assistant_action_refuse))
                }
                Button(
                    onClick = { onConfirm(true) },
                    modifier = Modifier.heightIn(min = Spacing.minTouchTarget).testTag("btn_assistant_allow"),
                ) {
                    Text(stringResource(Res.string.assistant_action_allow))
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun AssistantActionCardPreview() {
    PreviewSurface {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            AssistantActionCard(AssistantAction.SavePlan("Friday pizza"), onConfirm = {})
            AssistantActionCard(AssistantAction.CheckIngredient("Flour", checked = true), onConfirm = {})
            AssistantActionCard(AssistantAction.CheckIngredient("Flour", checked = false), onConfirm = {})
        }
    }
}
