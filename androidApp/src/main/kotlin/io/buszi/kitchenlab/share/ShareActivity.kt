package io.buszi.kitchenlab.share

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import io.buszi.kitchenlab.MainActivity

/**
 * Passes a text shared from another app to [MainActivity]. Android would open that one inside the task of the other
 * app, as a second copy that knows nothing about a recipe being edited in the first.
 */
class ShareActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // A text without a recipe opens the editor too, which then says so.
        val text = intent.takeIf { it.action == Intent.ACTION_SEND }?.getCharSequenceExtra(Intent.EXTRA_TEXT)?.toString().orEmpty()
        startActivity(MainActivity.openSharedIntent(this, text.take(MAX_LENGTH)))
        finish()
    }

    private companion object {
        /** Far above any recipe, and still small enough for the saved state of the editor. */
        const val MAX_LENGTH = 50_000
    }
}
