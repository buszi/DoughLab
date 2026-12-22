package io.buszi.doughlab.feature.pizza.assistant

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.buszi.doughlab.core.ai.assistant.CulinaryAssistant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.android.annotation.KoinViewModel
import org.koin.core.annotation.InjectedParam

/** The conversation lasts as long as the plan's screen. */
@KoinViewModel
class AssistantViewModel(
    @InjectedParam private val planId: String,
    private val assistant: CulinaryAssistant,
) : ViewModel() {

    private val mutableUiState = MutableStateFlow(AssistantUiState())
    val uiState: StateFlow<AssistantUiState> = mutableUiState.asStateFlow()

    /** Ignored while the previous question is still being answered. */
    fun ask(prompt: String) {
        val message = AssistantMessage(prompt.trim())
        if (message.prompt.isEmpty() || mutableUiState.value.isWaiting) return
        mutableUiState.update { it.copy(messages = it.messages + message) }
        viewModelScope.launch {
            val reply = assistant.ask(message.prompt, planId)
            mutableUiState.update { it.copy(messages = it.messages.dropLast(1) + message.copy(reply = reply)) }
        }
    }
}
