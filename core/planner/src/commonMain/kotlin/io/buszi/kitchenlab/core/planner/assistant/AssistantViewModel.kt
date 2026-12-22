package io.buszi.kitchenlab.core.planner.assistant

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.buszi.kitchenlab.core.ai.assistant.AssistantAction
import io.buszi.kitchenlab.core.ai.assistant.CulinaryAssistant
import kotlin.concurrent.Volatile
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.android.annotation.KoinViewModel
import org.koin.core.annotation.InjectedParam
import org.koin.core.annotation.Provided

/** The conversation lasts as long as the plan's screen. */
@KoinViewModel
class AssistantViewModel(
    @InjectedParam private val planId: String,
    @Provided private val assistant: CulinaryAssistant,
) : ViewModel() {

    private val mutableUiState = MutableStateFlow(AssistantUiState())
    val uiState: StateFlow<AssistantUiState> = mutableUiState.asStateFlow()

    @Volatile
    private var confirmation: CompletableDeferred<Boolean>? = null

    /** Ignored while the previous question is still being answered. */
    fun ask(prompt: String) {
        val message = AssistantMessage(prompt.trim())
        if (message.prompt.isEmpty() || mutableUiState.value.isWaiting) return
        mutableUiState.update { it.copy(messages = it.messages + message) }
        viewModelScope.launch {
            val reply = assistant.ask(message.prompt, planId, ::confirm)
            mutableUiState.update { it.copy(messages = it.messages.dropLast(1) + message.copy(reply = reply)) }
        }
    }

    /** The user's answer to [AssistantUiState.pendingAction]. */
    fun onConfirm(isConfirmed: Boolean) {
        confirmation?.complete(isConfirmed)
    }

    override fun onCleared() = assistant.endConversation(planId)

    private suspend fun confirm(action: AssistantAction): Boolean {
        val answer = CompletableDeferred<Boolean>()
        confirmation = answer
        mutableUiState.update { it.copy(pendingAction = action) }
        try {
            return answer.await()
        } finally {
            mutableUiState.update { it.copy(pendingAction = null) }
        }
    }
}
