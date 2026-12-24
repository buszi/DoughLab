package io.buszi.kitchenlab.core.planner.assistant

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import io.buszi.kitchenlab.core.ui.component.ShapeIcon
import io.buszi.kitchenlab.core.ui.component.SheetTitle
import io.buszi.kitchenlab.core.ui.component.SlideIn
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.ic_schedule
import io.buszi.kitchenlab.core.ui.resources.ic_sparkle
import io.buszi.kitchenlab.core.ui.theme.Spacing
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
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
    val scrollSpec = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    // Those from before the sheet was opened are there at once.
    val oldCount = remember { uiState.messages.size }
    LaunchedEffect(uiState, scrollState.maxValue) { scrollState.animateScrollTo(scrollState.maxValue, scrollSpec) }

    Column(
        modifier = modifier
            .testTag("assistant_sheet")
            .fillMaxWidth()
            .padding(horizontal = Spacing.screenHorizontal)
            .padding(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        SheetTitle(painterResource(CoreRes.drawable.ic_sparkle), stringResource(Res.string.ask_assistant))
        if (uiState.messages.isNotEmpty()) {
            Column(
                modifier = Modifier.weight(1f, fill = false).verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                uiState.messages.forEachIndexed { index, message ->
                    key(index) { Message(message, uiState.pendingAction, isNew = index >= oldCount) }
                }
                uiState.pendingAction?.let { action ->
                    key(action) { SlideIn(isNew = true, fromStart = true) { AssistantActionCard(action, onConfirm) } }
                }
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
                shape = MaterialTheme.shapes.extraLarge,
            )
            FilledIconButton(
                onClick = send,
                shapes = IconButtonDefaults.shapes(),
                modifier = Modifier.size(56.dp).testTag("btn_send_prompt"),
                enabled = canSend,
            ) {
                Icon(painterResource(Res.drawable.ic_send), stringResource(Res.string.assistant_send))
            }
        }
    }
}

/** @param isNew whether it slides in. Its reply always does, unless both were there before. */
@Composable
private fun Message(message: AssistantMessage, pendingAction: AssistantAction?, isNew: Boolean) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SlideIn(isNew, fromStart = false, Modifier.align(Alignment.End)) {
            Text(
                text = message.prompt,
                modifier = Modifier
                    .padding(start = 48.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, promptShape)
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .testTag("assistant_prompt"),
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
        val reply = message.reply
        if (reply != null) {
            val wasThere = remember { !isNew }
            SlideIn(isNew = !wasThere, fromStart = true) { Reply(reply) }
        } else if (pendingAction == null) {
            // The question to the user takes the place of "Thinking".
            SlideIn(isNew = true, fromStart = true) { Thinking() }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun Thinking() {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        LoadingIndicator(Modifier.size(40.dp))
        Text(stringResource(Res.string.assistant_waiting), Modifier.testTag("assistant_waiting"), color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun Reply(reply: AssistantReply) {
    val isProblem = reply is AssistantReply.Problem
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ShapeIcon(
            icon = painterResource(if (isProblem) CoreRes.drawable.ic_schedule else CoreRes.drawable.ic_sparkle),
            color = MaterialTheme.colorScheme.tertiaryContainer,
            tint = MaterialTheme.colorScheme.onTertiaryContainer,
        )
        Text(
            text = when (reply) {
                is AssistantReply.Text -> reply.text
                is AssistantReply.Changes -> listOfNotNull(
                    reply.done.names()?.let { stringResource(Res.string.assistant_done, it) },
                    reply.notDone.names()?.let { stringResource(Res.string.assistant_not_done, it) },
                ).joinToString("\n")
                is AssistantReply.Problem -> stringResource(reply.problem.textRes)
            },
            modifier = Modifier
                .weight(1f, fill = false)
                .background(MaterialTheme.colorScheme.surfaceContainerLowest, replyShape)
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .testTag("assistant_reply"),
            color = if (isProblem) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
        )
    }
}

/** The small corner points at who said it. */
private val promptShape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomEnd = 4.dp, bottomStart = 20.dp)
private val replyShape = RoundedCornerShape(topStart = 4.dp, topEnd = 20.dp, bottomEnd = 20.dp, bottomStart = 20.dp)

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
