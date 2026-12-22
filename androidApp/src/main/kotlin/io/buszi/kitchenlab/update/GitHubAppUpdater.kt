package io.buszi.kitchenlab.update

import io.buszi.kitchenlab.core.model.time.TimeCalculator
import io.buszi.kitchenlab.core.model.update.AppUpdate
import io.buszi.kitchenlab.core.model.update.AppUpdater
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

/**
 * Updates the app from its GitHub releases.
 *
 * @param isEnabled false for debug builds: their signature differs, so Android would refuse the update.
 */
class GitHubAppUpdater(
    private val client: GitHubReleaseClient,
    private val downloader: ApkDownloader,
    private val timeCalculator: TimeCalculator,
    private val currentVersionCode: Long,
    private val isEnabled: Boolean,
) : AppUpdater {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var checkJob: Job? = null
    private var installJob: Job? = null
    private var checkedAt: Instant? = null
    private var apk: GitHubAsset? = null

    private val mutableAvailableUpdate = MutableStateFlow<AppUpdate?>(null)
    override val availableUpdate: StateFlow<AppUpdate?> = mutableAvailableUpdate.asStateFlow()

    /** Looks for a newer version, at most once an hour. */
    fun check() {
        val isRecent = checkedAt?.let { timeCalculator.now() - it < 1.hours } ?: false
        if (!isEnabled || isRecent || checkJob?.isActive == true || installJob?.isActive == true) return
        checkJob = scope.launch {
            val release = client.latestRelease() ?: return@launch
            val versionCode = release.versionCode ?: return@launch
            checkedAt = timeCalculator.now()
            if (versionCode <= currentVersionCode) {
                // The APK this version was installed from isn't needed anymore.
                withContext(Dispatchers.IO) { downloader.clear() }
            } else if (installJob?.isActive != true) {
                apk = release.apk ?: return@launch
                mutableAvailableUpdate.value = AppUpdate(release.versionName)
            }
        }
    }

    override fun install() {
        val asset = apk ?: return
        if (installJob?.isActive == true) return
        installJob = scope.launch {
            mutableAvailableUpdate.update { it?.copy(isDownloading = true) }
            val file = withContext(Dispatchers.IO) { downloader.download(asset) }
            mutableAvailableUpdate.update { it?.copy(isDownloading = false) }
            if (file != null) downloader.open(file)
        }
    }
}
