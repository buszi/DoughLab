package io.buszi.kitchenlab.assistant

import android.content.Context
import android.content.pm.PackageManager
import android.util.Log
import com.google.mlkit.genai.agent.Agent
import com.google.mlkit.genai.agent.AgentCompactionConfig
import com.google.mlkit.genai.agent.AgentCompactionConfig.Strategy
import com.google.mlkit.genai.agent.AgentRunner
import com.google.mlkit.genai.agent.AppFunctionAgentTools
import com.google.mlkit.genai.agent.textTokens
import com.google.mlkit.genai.common.FeatureStatus
import com.google.mlkit.genai.common.GenAiException
import com.google.mlkit.genai.prompt.Content
import com.google.mlkit.genai.prompt.Generation
import com.google.mlkit.genai.prompt.GenerativeModel
import com.google.mlkit.genai.prompt.ModelPreference
import com.google.mlkit.genai.prompt.ModelReleaseStage
import com.google.mlkit.genai.prompt.generationConfig
import com.google.mlkit.genai.prompt.modelConfig
import io.buszi.kitchenlab.core.ai.assistant.AssistantAction
import io.buszi.kitchenlab.core.ai.assistant.AssistantProblem
import io.buszi.kitchenlab.core.ai.assistant.AssistantReply
import io.buszi.kitchenlab.core.ai.assistant.CulinaryAssistant
import io.buszi.kitchenlab.core.ai.usecase.DescribeSavedPlanUseCase
import io.buszi.kitchenlab.core.ai.usecase.toModelText
import io.buszi.kitchenlab.core.model.time.TimeCalculator
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.fold
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

/** Runs on the phone with Gemini Nano 4, which gets every number from the app's own functions. */
class GeminiNanoAssistant(
    private val context: Context,
    private val describePlan: DescribeSavedPlanUseCase,
    private val timeCalculator: TimeCalculator,
) : CulinaryAssistant {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val conversations = ConcurrentHashMap<String, Conversation>()
    private var downloadJob: Job? = null

    /** Pixel 10 phones have Nano 4 only as a preview for now. Newer ones have it as the stable model. */
    private val previewModel by lazy {
        Generation.getClient(
            generationConfig {
                modelConfig = modelConfig {
                    releaseStage = ModelReleaseStage.PREVIEW
                    preference = ModelPreference.FAST
                }
            },
        )
    }
    private val stableModel by lazy { Generation.getClient() }

    override val isSupported: Boolean by lazy {
        try {
            context.packageManager.getPackageInfo("com.google.android.aicore", 0)
            true
        } catch (_: PackageManager.NameNotFoundException) {
            false
        }
    }

    override suspend fun ask(
        prompt: String,
        planId: String,
        confirm: suspend (AssistantAction) -> Boolean,
    ): AssistantReply = withContext(Dispatchers.Default) {
        try {
            val model = findModel() ?: return@withContext AssistantReply.Problem(AssistantProblem.NOT_SET_UP)
            if (model.checkStatus() != FeatureStatus.AVAILABLE) {
                download(model)
                return@withContext AssistantReply.Problem(AssistantProblem.DOWNLOADING)
            }
            val conversation = conversations[planId] ?: startConversation(model, planId).also { conversations[planId] = it }
            conversation.confirm = confirm
            answer(conversation, planId, question(prompt, planId))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // The library is an alpha, so any failure has to end up in the chat instead of closing the app.
            Log.w(TAG, "Couldn't answer", e)
            val problem = (e as? GenAiException)?.toProblem() ?: AssistantProblem.FAILED
            // The conversation may be too long or broken.
            if (problem == AssistantProblem.FAILED) endConversation(planId)
            AssistantReply.Problem(problem)
        }
    }

    private suspend fun answer(conversation: Conversation, planId: String, question: String): AssistantReply {
        var message = question
        repeat(MAX_ROUNDS) {
            val answer = conversation.runner.getOrCreateSession(planId)
                .runAsync(Content.builder().text(message).build())
                .textTokens()
                .fold("") { text, token -> text + token }
                .trim()
            val calls = WrittenCallParser.parse(answer, PlanTool.NAMES)
            if (calls.isEmpty()) {
                check(answer.isNotEmpty() && "<ctrl" !in answer) { "The model gave a damaged answer: $answer" }
                return AssistantReply.Text(answer)
            }

            val results = calls.map { call -> call to conversation.tools.getValue(call.name).execute(call.args) }
            val changes = results.mapNotNull { (call, result) ->
                conversation.tools.getValue(call.name).actionFor(call.args)?.let { it to (PlanTool.ERROR !in result) }
            }
            if (changes.size == calls.size) {
                val (done, notDone) = changes.partition { (_, isDone) -> isDone }
                return AssistantReply.Changes(done.map { it.first }, notDone.map { it.first })
            }
            message = results.joinToString("\n", postfix = "\nNow answer my question.") { (call, result) -> "Result of ${call.name}: $result" }
        }
        error("The model keeps writing function calls")
    }

    override fun endConversation(planId: String) {
        conversations.remove(planId)?.runner?.close()
    }

    /** Agents need Gemini Nano 4. */
    private suspend fun findModel(): GenerativeModel? = when {
        previewModel.checkStatus() != FeatureStatus.UNAVAILABLE -> previewModel
        stableModel.checkStatus() != FeatureStatus.UNAVAILABLE && stableModel.getBaseModelName().startsWith("nano-v4") -> stableModel
        else -> null
    }

    private fun download(model: GenerativeModel) {
        if (downloadJob?.isActive == true) return
        downloadJob = scope.launch {
            model.download().catch { Log.w(TAG, "Couldn't download the model", it) }.collect()
        }
    }

    private suspend fun startConversation(model: GenerativeModel, planId: String): Conversation {
        val conversation = Conversation()
        val tools = AppFunctionAgentTools.discover(context)
            .filter { it.name in PlanTool.NAMES }
            .map { tool -> PlanTool(tool, planId) { conversation.confirm(it) } }
        conversation.tools = tools.associateBy { it.name }
        // Android needs a moment to find the functions after an installation.
        check(tools.isNotEmpty()) { "Android hasn't found the app's functions yet" }
        val agent = Agent.builder()
            .setName("KitchenLab")
            .setInstructions(INSTRUCTIONS)
            .addTools(tools)
            // Plans take a lot of the model's small memory, so older questions are forgotten.
            .setCompactionConfig(
                AgentCompactionConfig.withTurnInterval(compactionInterval = 4, overlapSize = 2, strategy = Strategy.SLIDING_WINDOW),
            )
            .build()
        conversation.runner = AgentRunner(context, agent, model)
        return conversation
    }

    /** Every question comes with the plan as it is now. Left to look it up, the model often didn't. */
    private suspend fun question(prompt: String, planId: String) = """
        |The plan open on the screen:
        |${describePlan(planId)}
        |
        |Now: ${timeCalculator.toLocal(timeCalculator.now()).toModelText()}
        |
        |Question: $prompt
    """.trimMargin()

    private fun GenAiException.toProblem(): AssistantProblem = when (errorCode) {
        GenAiException.ErrorCode.BUSY,
        GenAiException.ErrorCode.PER_APP_BATTERY_USE_QUOTA_EXCEEDED,
        -> AssistantProblem.BUSY

        GenAiException.ErrorCode.NOT_AVAILABLE,
        GenAiException.ErrorCode.NOT_SUPPORTED,
        GenAiException.ErrorCode.FEATURE_NOT_FOUND,
        GenAiException.ErrorCode.AICORE_INCOMPATIBLE,
        GenAiException.ErrorCode.NEEDS_SYSTEM_UPDATE,
        -> AssistantProblem.NOT_SET_UP

        else -> AssistantProblem.FAILED
    }

    private class Conversation {
        lateinit var runner: AgentRunner
        var tools: Map<String, PlanTool> = emptyMap()

        @Volatile
        var confirm: suspend (AssistantAction) -> Boolean = { false }
    }

    private companion object {
        const val TAG = "GeminiNanoAssistant"

        /** How many times the model may write out function calls before it has to answer. */
        const val MAX_ROUNDS = 3

        val INSTRUCTIONS = """
            You help with homemade pizza and focaccia in the KitchenLab app. Every message has the plan open on the user's screen, then a question. "This plan", "the dough" or "it" means that plan.
            Answer questions about it from that text, and copy its numbers and times exactly. Use the newest text, because the plan can change.
            To tick or untick an ingredient, call updateIngredientChecked with planId "${PlanTool.OPEN_PLAN}" and only the name of the ingredient, without its amount.
            For the amounts of a different dough, call calculatePizzaDough. Never calculate them yourself.
            Call createAndSavePizzaPlan only when the user asks to save a new plan. The dough of a saved plan can't be changed.
            Yeast is always fresh yeast.
            Answer briefly, in the language of the question, without Markdown.
        """.trimIndent()
    }
}
