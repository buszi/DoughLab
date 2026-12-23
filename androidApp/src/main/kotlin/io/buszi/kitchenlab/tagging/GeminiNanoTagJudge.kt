package io.buszi.kitchenlab.tagging

import android.app.ActivityManager
import android.app.ActivityManager.RunningAppProcessInfo
import android.util.Log
import com.google.mlkit.genai.common.DownloadStatus
import com.google.mlkit.genai.common.FeatureStatus
import com.google.mlkit.genai.common.GenAiException
import com.google.mlkit.genai.common.GenAiException.ErrorCode
import com.google.mlkit.genai.decision.BooleanQuestion
import com.google.mlkit.genai.decision.Content
import com.google.mlkit.genai.decision.DecisionMaking
import com.google.mlkit.genai.decision.DecisionRequest
import com.google.mlkit.genai.decision.TextPart
import io.buszi.kitchenlab.BuildConfig
import io.buszi.kitchenlab.core.ai.tagging.TagJudge
import kotlin.math.roundToInt
import kotlin.time.measureTimedValue
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext

/** Runs on the phone with Gemini Nano, through ML Kit's Decisions API. */
class GeminiNanoTagJudge : TagJudge {

    private val model by lazy { DecisionMaking.getClient() }

    override suspend fun prepare(): Boolean = withContext(Dispatchers.Default) {
        try {
            val isReady = when (model.checkStatus()) {
                FeatureStatus.AVAILABLE -> true
                FeatureStatus.UNAVAILABLE -> false
                else -> model.download().firstOrNull { it is DownloadStatus.DownloadCompleted || it is DownloadStatus.DownloadFailed } is
                    DownloadStatus.DownloadCompleted
            }
            if (isReady) model.warmup()
            isReady
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "The AI can't be used", e)
            false
        }
    }

    override suspend fun judge(recipe: String, tagNames: List<String>): List<Float>? = withContext(Dispatchers.Default) {
        try {
            val (likelihoods, duration) = measureTimedValue { decide(recipe, tagNames) }
            // Only for trying it out. The real app doesn't write down what the user cooks.
            if (BuildConfig.BUILD_TYPE != "release") {
                val answers = tagNames.zip(likelihoods).joinToString { (name, likelihood) -> "$name ${(likelihood * 100).roundToInt()}%" }
                Log.i(TAG, "${recipe.lineSequence().first()}, ${recipe.length} characters, ${duration.inWholeMilliseconds} ms: $answers")
            }
            likelihoods
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // The library is an alpha, and the caller can do without any answer.
            Log.w(TAG, "Couldn't judge a recipe", e)
            null
        }
    }

    private suspend fun decide(recipe: String, tagNames: List<String>): List<Float> {
        var retries = 0
        while (true) {
            try {
                return ask(recipe, tagNames)
            } catch (e: GenAiException) {
                Log.w(TAG, "Error ${e.errorCode} with ${tagNames.size} tags and ${recipe.length} characters: ${e.message}")
                when {
                    // The limit is far below the documented one. The end of a recipe says the least about it.
                    e.errorCode == ErrorCode.REQUEST_TOO_LARGE -> return when {
                        tagNames.size > 1 -> tagNames.chunked((tagNames.size + 1) / 2).flatMap { decide(recipe, it) }
                        recipe.length > MIN_LENGTH -> decide(recipe.take(recipe.length / 2), tagNames)
                        else -> throw e
                    }
                    // The user has left the app for a while.
                    e.errorCode == ErrorCode.BACKGROUND_USE_BLOCKED && !isInForeground() -> while (!isInForeground()) delay(POLL_MILLIS)
                    e.errorCode != ErrorCode.BUSY && e.errorCode != ErrorCode.BACKGROUND_USE_BLOCKED -> throw e
                    ++retries > MAX_RETRIES || e.retryDelay.toMillis() > MAX_DELAY_MILLIS -> throw e
                    else -> delay(e.retryDelay.toMillis().takeIf { it > 0 } ?: (POLL_MILLIS * retries))
                }
            }
        }
    }

    private suspend fun ask(recipe: String, tagNames: List<String>): List<Float> {
        // The name alone gave better answers than longer questions.
        val questions = tagNames.mapIndexed { index, name -> BooleanQuestion(index.toString(), "Does the tag \"$name\" fit this recipe?") }
        val response = model.decide(DecisionRequest(Content(TextPart(recipe)), questions))
        return questions.map { checkNotNull(response.booleanResult(it.id)).probabilityTrue }
    }

    private fun isInForeground(): Boolean {
        val process = RunningAppProcessInfo()
        ActivityManager.getMyMemoryState(process)
        return process.importance == RunningAppProcessInfo.IMPORTANCE_FOREGROUND
    }

    private companion object {
        const val TAG = "GeminiNanoTagJudge"
        const val MAX_RETRIES = 3
        const val POLL_MILLIS = 1_000L

        /** Longer than this, comparing names is better than waiting. */
        const val MAX_DELAY_MILLIS = 10_000L

        /** A shorter part of a recipe isn't worth asking about. */
        const val MIN_LENGTH = 400
    }
}
