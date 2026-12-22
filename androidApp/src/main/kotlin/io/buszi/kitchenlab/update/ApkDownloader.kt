package io.buszi.kitchenlab.update

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import androidx.core.net.toUri
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

/** Downloads APKs with Android's download manager, which shows the progress as a notification. */
class ApkDownloader(private val context: Context) {
    private val manager = context.getSystemService(DownloadManager::class.java)

    /** Returns null if the download failed or was cancelled. An APK that is already there isn't downloaded again. */
    suspend fun download(asset: GitHubAsset): Uri? {
        findDownloaded(asset.name)?.let { return it }
        clear()
        val id = manager.enqueue(
            DownloadManager.Request(asset.downloadUrl.toUri())
                .setTitle(asset.name)
                .setMimeType(APK_TYPE)
                .setDestinationInExternalFilesDir(context, Environment.DIRECTORY_DOWNLOADS, asset.name)
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED),
        )
        while (true) {
            when (status(id)) {
                DownloadManager.STATUS_SUCCESSFUL -> return manager.getUriForDownloadedFile(id)
                DownloadManager.STATUS_FAILED, null -> return null
                else -> delay(500.milliseconds)
            }
        }
    }

    /** Opens the system's installer, which also asks for the permission to install apps. */
    fun open(apk: Uri) = context.startActivity(
        Intent(Intent.ACTION_VIEW)
            .setDataAndType(apk, APK_TYPE)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            // Start over instead of returning to an unfinished installation.
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK),
    )

    /** Deletes all downloaded APKs. */
    fun clear() {
        val ids = manager.query(DownloadManager.Query()).use { cursor ->
            val idColumn = cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_ID)
            buildList { while (cursor.moveToNext()) add(cursor.getLong(idColumn)) }
        }
        if (ids.isNotEmpty()) manager.remove(*ids.toLongArray())
    }

    private fun findDownloaded(name: String): Uri? {
        val query = DownloadManager.Query().setFilterByStatus(DownloadManager.STATUS_SUCCESSFUL)
        return manager.query(query).use { cursor ->
            val idColumn = cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_ID)
            val titleColumn = cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_TITLE)
            while (cursor.moveToNext()) {
                if (cursor.getString(titleColumn) == name) return manager.getUriForDownloadedFile(cursor.getLong(idColumn))
            }
            null
        }
    }

    /** Null once the user has cancelled the download. */
    private fun status(id: Long): Int? = manager.query(DownloadManager.Query().setFilterById(id)).use { cursor ->
        if (cursor.moveToFirst()) cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS)) else null
    }

    private companion object {
        const val APK_TYPE = "application/vnd.android.package-archive"
    }
}
