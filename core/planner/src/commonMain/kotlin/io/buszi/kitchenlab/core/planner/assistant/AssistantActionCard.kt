package io.buszi.kitchenlab.core.planner.assistant

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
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
import io.buszi.kitchenlab.core.ai.assistant.AssistantAction
import io.buszi.kitchenlab.core.planner.resources.Res
import io.buszi.kitchenlab.core.planner.resources.assistant_action_allow
import io.buszi.kitchenlab.core.planner.resources.assistant_action_check
import io.buszi.kitchenlab.core.planner.resources.assistant_action_refuse
import io.buszi.kitchenlab.core.planner.resources.assistant_action_save
import io.buszi.kitchenlab.core.planner.resources.assistant_action_uncheck
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.ic_basket
import io.buszi.kitchenlab.core.ui.resources.ic_bookmark
import io.buszi.kitchenlab.core.ui.theme.Spacing
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

/** Asks the user whether the assistant may change something. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun AssistantActionCard(action: AssistantAction, onConfirm: (isConfirmed: Boolean) -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().testTag("assistant_action"),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
    ) {
        Column(Modifier.padding(Spacing.cardPadding), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(painterResource(if (action is AssistantAction.SavePlan) CoreRes.drawable.ic_bookmark else CoreRes.drawable.ic_basket), contentDescription = null)
                Text(
                    text = when (action) {
                        is AssistantAction.SavePlan -> stringResource(Res.string.assistant_action_save, action.name)
                        is AssistantAction.CheckIngredient -> stringResource(
                            if (action.checked) Res.string.assistant_action_check else Res.string.assistant_action_uncheck,
                            action.name,
                        )
                    },
                    modifier = Modifier.testTag("assistant_action_text"),
                )
            }
            Row(Modifier.align(Alignment.End), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(
                    onClick = { onConfirm(false) },
                    shapes = ButtonDefaults.shapes(),
                    modifier = Modifier.heightIn(min = Spacing.minTouchTarget).testTag("btn_assistant_refuse"),
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSecondaryContainer),
                ) {
                    Text(stringResource(Res.string.assistant_action_refuse))
                }
                Button(
                    onClick = { onConfirm(true) },
                    shapes = ButtonDefaults.shapes(),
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
