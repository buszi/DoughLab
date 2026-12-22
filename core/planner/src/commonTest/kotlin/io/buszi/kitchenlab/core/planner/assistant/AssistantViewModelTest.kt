package io.buszi.kitchenlab.core.planner.assistant

import io.buszi.kitchenlab.core.ai.assistant.AssistantAction
import io.buszi.kitchenlab.core.ai.assistant.AssistantReply
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class AssistantViewModelTest {

    private val tickFlour = AssistantAction.CheckIngredient("flour", checked = true)
    private val reply = CompletableDeferred<AssistantReply>()
    private val assistant = FakeAssistant { prompt, confirm ->
        if (prompt == "Tick the flour") AssistantReply.Text("Allowed: ${confirm(tickFlour)}") else reply.await()
    }
    private val viewModel by lazy { AssistantViewModel("7", assistant) }

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun asksOneQuestionAtATimeAboutThePlan() {
        viewModel.ask("  ")
        viewModel.ask(" How much flour? ")
        assertTrue(viewModel.uiState.value.isWaiting)
        viewModel.ask("Hello?")
        assertEquals(listOf("How much flour?" to "7"), assistant.asked)

        val answer = AssistantReply.Text("1 kg")
        reply.complete(answer)
        assertFalse(viewModel.uiState.value.isWaiting)
        assertEquals(listOf(AssistantMessage("How much flour?", answer)), viewModel.uiState.value.messages)
    }

    @Test
    fun asksBeforeChangingAnything() {
        for (answer in listOf(true, false)) {
            viewModel.ask("Tick the flour")
            assertEquals(tickFlour, viewModel.uiState.value.pendingAction)

            viewModel.onConfirm(answer)
            assertNull(viewModel.uiState.value.pendingAction)
            assertEquals(AssistantReply.Text("Allowed: $answer"), viewModel.uiState.value.messages.last().reply)
        }
    }
}
