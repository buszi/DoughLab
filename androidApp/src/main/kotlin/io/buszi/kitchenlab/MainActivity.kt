package io.buszi.kitchenlab

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import io.buszi.kitchenlab.navigation.OpenRequest
import io.buszi.kitchenlab.update.GitHubAppUpdater
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import org.koin.android.ext.android.inject

class MainActivity : ComponentActivity() {
    private val updater: GitHubAppUpdater by inject()
    private val openRequests = Channel<OpenRequest>(Channel.CONFLATED)
    private val sharedTexts = Channel<String>(Channel.CONFLATED)

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        // Recreating the activity, or reopening it from recents, delivers the old intent again.
        val isOldIntent = savedInstanceState != null || intent.flags and Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY != 0
        if (!isOldIntent) read(intent)

        val requests = openRequests.receiveAsFlow()
        val texts = sharedTexts.receiveAsFlow()
        setContent {
            App(requests, texts)
        }
    }

    override fun onStart() {
        super.onStart()
        updater.check()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        read(intent)
    }

    private fun read(intent: Intent) {
        requestPlan(intent)
        intent.getStringExtra(EXTRA_PLANNED_RECIPE_ID)?.let { openRequests.trySend(OpenRequest.Cooking(it)) }
        intent.getStringExtra(EXTRA_SHARED_TEXT)?.let { sharedTexts.trySend(it) }
    }

    private fun requestPlan(intent: Intent) {
        val plannerId = intent.getStringExtra(EXTRA_PLANNER_ID) ?: return
        val planId = intent.getStringExtra(EXTRA_PLAN_ID) ?: return
        openRequests.trySend(OpenRequest.Plan(plannerId, planId))
    }

    companion object {
        private const val EXTRA_PLANNER_ID = "planner_id"
        private const val EXTRA_PLAN_ID = "plan_id"
        private const val EXTRA_PLANNED_RECIPE_ID = "planned_recipe_id"
        private const val EXTRA_SHARED_TEXT = "shared_text"

        fun openPlanIntent(context: Context, plannerId: String, planId: String): Intent =
            Intent(context, MainActivity::class.java)
                .putExtra(EXTRA_PLANNER_ID, plannerId)
                .putExtra(EXTRA_PLAN_ID, planId)

        fun openCookingIntent(context: Context, plannedRecipeId: String): Intent =
            Intent(context, MainActivity::class.java).putExtra(EXTRA_PLANNED_RECIPE_ID, plannedRecipeId)

        /** Brings the app to the front as it is, if it is already open. */
        fun openSharedIntent(context: Context, text: String): Intent =
            Intent(context, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                .putExtra(EXTRA_SHARED_TEXT, text)
    }
}
