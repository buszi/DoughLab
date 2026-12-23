package io.buszi.kitchenlab.log

import android.app.Activity
import android.app.Application
import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.net.Uri
import android.os.Bundle
import android.util.Log
import io.buszi.kitchenlab.MainActivity

/** Puts a [LogButton] on top of the app. Hidden with `adb shell setprop log.tag.KitchenLabLogs SUPPRESS`, as the end-to-end tests do. */
class LogButtonInstaller : ContentProvider(), Application.ActivityLifecycleCallbacks {

    override fun onCreate(): Boolean {
        (context?.applicationContext as Application).registerActivityLifecycleCallbacks(this)
        return true
    }

    /** Any earlier, and the activity would take the button for its own content. */
    override fun onActivityPostCreated(activity: Activity, savedInstanceState: Bundle?) {
        if (activity is MainActivity && Log.isLoggable("KitchenLabLogs", Log.INFO)) LogButton(activity).show()
    }

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) = Unit
    override fun onActivityStarted(activity: Activity) = Unit
    override fun onActivityResumed(activity: Activity) = Unit
    override fun onActivityPaused(activity: Activity) = Unit
    override fun onActivityStopped(activity: Activity) = Unit
    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit
    override fun onActivityDestroyed(activity: Activity) = Unit

    override fun query(uri: Uri, projection: Array<String>?, selection: String?, selectionArgs: Array<String>?, sortOrder: String?): Cursor? = null
    override fun getType(uri: Uri): String? = null
    override fun insert(uri: Uri, values: ContentValues?): Uri? = null
    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<String>?) = 0
    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<String>?) = 0
}
