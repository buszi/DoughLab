package io.buszi.doughlab.core.model.update

/** A newer version of the app. */
data class AppUpdate(val versionName: String, val isDownloading: Boolean = false)
