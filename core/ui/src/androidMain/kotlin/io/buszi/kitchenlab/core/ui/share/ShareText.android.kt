package io.buszi.kitchenlab.core.ui.share

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

@Composable
actual fun rememberShareText(): (title: String, text: String) -> Unit {
    val context = LocalContext.current
    return remember(context) { { title, text -> context.shareText(title, text) } }
}

private fun Context.shareText(title: String, text: String) {
    val send = Intent(Intent.ACTION_SEND)
        .setType("text/plain")
        .putExtra(Intent.EXTRA_SUBJECT, title)
        .putExtra(Intent.EXTRA_TITLE, title)
        .putExtra(Intent.EXTRA_TEXT, text)
    startActivity(Intent.createChooser(send, null).putExtra(Intent.EXTRA_EXCLUDE_COMPONENTS, ownTargets(send)))
}

/** This app takes shared text too, but only recipes. */
private fun Context.ownTargets(send: Intent): Array<ComponentName> =
    packageManager.queryIntentActivities(Intent(send).setPackage(packageName), 0)
        .map { ComponentName(it.activityInfo.packageName, it.activityInfo.name) }
        .toTypedArray()
