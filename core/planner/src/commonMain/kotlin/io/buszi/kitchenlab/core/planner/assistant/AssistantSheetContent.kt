package io.buszi.kitchenlab.core.planner.assistant

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.ai.assistant.AssistantAction
import io.buszi.kitchenlab.core.ai.assistant.AssistantProblem
import io.buszi.kitchenlab.core.ai.assistant.AssistantReply
import io.buszi.kitchenlab.core.planner.resources.Res
import io.buszi.kitchenlab.core.planner.resources.ask_assistant
import io.buszi.kitchenlab.core.planner.resources.assistant_busy
import io.buszi.kitchenlab.core.planner.resources.assistant_done
import io.buszi.kitchenlab.core.planner.resources.assistant_downloading
import io.buszi.kitchenlab.core.planner.resources.assistant_failed
import io.buszi.kitchenlab.core.planner.resources.assistant_hint
import io.buszi.kitchenlab.core.planner.resources.assistant_not_done
import io.buszi.kitchenlab.core.planner.resources.assistant_not_set_up
import io.buszi.kitchenlab.core.planner.resources.assistant_send
import io.buszi.kitchenlab.core.planner.resources.assistant_waiting
import io.buszi.kitchenlab.core.planner.resources.ic_send
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.theme.Spacing
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun AssistantSheetContent(
    uiState: AssistantUiState,
    onAsk: (prompt: String) -> Unit,
    onConfirm: (isConfirmed: Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    var prompt by rememberSaveable { mutableStateOf("") }
    val canSend = prompt.isNotBlank() && !uiState.isWaiting
    val send = {
        if (canSend) {
            onAsk(prompt)
            prompt = ""
        }
    }
    val scrollState = rememberScrollState()
    LaunchedEffect(uiState, scrollState.maxValue) { scrollState.animateScrollTo(scrollState.maxValue) }

    Column(
        modifier = modifier
            .testTag("assistant_sheet")
            .fillMaxWidth()
            .padding(horizontal = Spacing.screenHorizontal)
            .padding(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(stringResource(Res.string.ask_assistant), style = MaterialTheme.typography.titleLarge)
        if (uiState.messages.isNotEmpty()) {
            Column(
                modifier = Modifier.weight(1f, fill = false).verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                uiState.messages.forEach { Message(it, uiState.pendingAction) }
                uiState.pendingAction?.let { AssistantActionCard(it, onConfirm) }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = prompt,
                onValueChange = { prompt = it },
                modifier = Modifier.weight(1f).testTag("input_assistant_prompt"),
                placeholder = { Text(stringResource(Res.string.assistant_hint)) },
                keyboardOptions = KeyboardOptions(KeyboardCapitalization.Sentences, imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { send() }),
                maxLines = 4,
            )
            FilledIconButton(
                onClick = send,
                modifier = Modifier.size(Spacing.minTouchTarget).testTag("btn_send_prompt"),
                enabled = canSend,
            ) {
                Icon(painterResource(Res.drawable.ic_send), stringResource(Res.string.assistant_send))
            }
        }
    }
}

@Composable
private fun Message(message: AssistantMessage, pendingAction: AssistantAction?) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = message.prompt,
            modifier = Modifier
                .align(Alignment.End)
                .background(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.shapes.medium)
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .testTag("assistant_prompt"),
            color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
        when (val reply = message.reply) {
            // The question to the user takes the place of "Thinking".
            null -> if (pendingAction == null) Text(
                text = stringResource(Res.string.assistant_waiting),
                modifier = Modifier.testTag("assistant_waiting"),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            is AssistantReply.Text -> Text(reply.text, Modifier.testTag("assistant_reply"))
            is AssistantReply.Changes -> Text(
                text = listOfNotNull(
                    reply.done.names()?.let { stringResource(Res.string.assistant_done, it) },
                    reply.notDone.names()?.let { stringResource(Res.string.assistant_not_done, it) },
                ).joinToString("\n"),
                modifier = Modifier.testTag("assistant_reply"),
            )
            is AssistantReply.Problem -> Text(
                text = stringResource(reply.problem.textRes),
                modifier = Modifier.testTag("assistant_reply"),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private fun List<AssistantAction>.names(): String? = takeIf { it.isNotEmpty() }?.joinToString { it.name }

private val AssistantProblem.textRes: StringResource
    get() = when (this) {
        AssistantProblem.NOT_SET_UP -> Res.string.assistant_not_set_up
        AssistantProblem.DOWNLOADING -> Res.string.assistant_downloading
        AssistantProblem.BUSY -> Res.string.assistant_busy
        AssistantProblem.FAILED -> Res.string.assistant_failed
    }

@PreviewLightDark
@Composable
private fun EmptyPreview() {
    PreviewSurface { AssistantSheetContent(AssistantUiState(), {}, {}) }
}

@PreviewLightDark
@Composable
private fun ConversationPreview() {
    val messages = listOf(
        AssistantMessage("I only have 420 g of flour", AssistantReply.Text("That makes 2 balls of 260 g, with 110 g of flour to spare.")),
        AssistantMessage("And with biga?", AssistantReply.Problem(AssistantProblem.BUSY)),
        AssistantMessage(
            prompt = "Tick the salt and the oil",
            reply = AssistantReply.Changes(
                done = listOf(AssistantAction.CheckIngredient("Salt", checked = true)),
                notDone = listOf(AssistantAction.CheckIngredient("Olive oil", checked = true)),
            ),
        ),
        AssistantMessage("Tick the flour"),
    )
    PreviewSurface { AssistantSheetContent(AssistantUiState(messages, AssistantAction.CheckIngredient("Flour", checked = true)), {}, {}) }
}
