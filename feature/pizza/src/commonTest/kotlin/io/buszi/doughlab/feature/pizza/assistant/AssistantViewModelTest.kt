package io.buszi.doughlab.feature.pizza.assistant

import io.buszi.doughlab.core.ai.assistant.AssistantReply
import io.buszi.doughlab.core.ai.assistant.CulinaryAssistant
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
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class AssistantViewModelTest {

    private val asked = mutableListOf<Pair<String, String?>>()
    private val reply = CompletableDeferred<AssistantReply>()
    private val assistant = object : CulinaryAssistant {
        override suspend fun ask(prompt: String, activePlanId: String?): AssistantReply {
            asked += prompt to activePlanId
            return reply.await()
        }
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
        assertEquals(listOf<Pair<String, String?>>("How much flour?" to "7"), asked)

        val answer = AssistantReply.Text("1 kg")
        reply.complete(answer)
        assertFalse(viewModel.uiState.value.isWaiting)
        assertEquals(listOf(AssistantMessage("How much flour?", answer)), viewModel.uiState.value.messages)
    }
}
