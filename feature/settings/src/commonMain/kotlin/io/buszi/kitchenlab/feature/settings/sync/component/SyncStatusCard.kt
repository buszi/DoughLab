package io.buszi.kitchenlab.feature.settings.sync.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.sync.SyncFailure
import io.buszi.kitchenlab.core.sync.SyncState
import io.buszi.kitchenlab.core.sync.Waiting
import io.buszi.kitchenlab.core.ui.component.ShapeIcon
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.ic_cloud_off
import io.buszi.kitchenlab.core.ui.theme.tabular
import io.buszi.kitchenlab.feature.settings.resources.Res
import io.buszi.kitchenlab.feature.settings.resources.ic_cloud_done
import io.buszi.kitchenlab.feature.settings.resources.ic_cloud_sync
import io.buszi.kitchenlab.feature.settings.resources.sync_done
import io.buszi.kitchenlab.feature.settings.resources.sync_failed
import io.buszi.kitchenlab.feature.settings.resources.sync_photos_need_wifi
import io.buszi.kitchenlab.feature.settings.resources.sync_photos_waiting
import io.buszi.kitchenlab.feature.settings.resources.sync_refused
import io.buszi.kitchenlab.feature.settings.resources.sync_running
import io.buszi.kitchenlab.feature.settings.resources.sync_waiting
import io.buszi.kitchenlab.feature.settings.sync.model.SyncUiState
import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

/** Whether the server has everything, and if not, why. */
@Composable
internal fun SyncStatusCard(uiState: SyncUiState.Connected, modifier: Modifier = Modifier) {
    val sync = uiState.sync
    val waitingCount = uiState.waiting.changes
    val photoCount = uiState.waiting.photos
    val photosText = stringResource(if (uiState.waiting.needsWifi && !sync.isSyncing) Res.string.sync_photos_need_wifi else Res.string.sync_photos_waiting, photoCount)
    val arePhotosInTitle = photoCount > 0 && waitingCount == 0 && !sync.isSyncing && sync.failure == null
    val hasFailed = sync.failure != null && !sync.isSyncing
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.fillMaxWidth().testTag("sync_status_card"),
        shape = MaterialTheme.shapes.extraLarge,
        color = if (hasFailed) colors.errorContainer else colors.primaryContainer,
        contentColor = if (hasFailed) colors.onErrorContainer else colors.onPrimaryContainer,
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                ShapeIcon(
                    icon = painterResource(
                        when {
                            hasFailed -> CoreRes.drawable.ic_cloud_off
                            sync.isSyncing || waitingCount > 0 || photoCount > 0 -> Res.drawable.ic_cloud_sync
                            else -> Res.drawable.ic_cloud_done
                        },
                    ),
                    color = if (hasFailed) colors.error else colors.primary,
                    tint = if (hasFailed) colors.onError else colors.onPrimary,
                    size = 56.dp,
                )
                Text(
                    text = when {
                        sync.isSyncing -> stringResource(Res.string.sync_running)
                        hasFailed -> stringResource(Res.string.sync_failed)
                        waitingCount > 0 -> stringResource(Res.string.sync_waiting, waitingCount)
                        arePhotosInTitle -> photosText
                        else -> stringResource(Res.string.sync_done)
                    },
                    modifier = Modifier.testTag("sync_status").semantics { liveRegion = LiveRegionMode.Polite },
                    style = MaterialTheme.typography.titleLarge.tabular(),
                )
            }
            val textStyle = MaterialTheme.typography.bodyMedium.tabular()
            if (hasFailed) sync.failure?.let { Text(failureText(it), Modifier.testTag("sync_failure"), style = textStyle) }
            if (hasFailed && waitingCount > 0) Text(stringResource(Res.string.sync_waiting, waitingCount), Modifier.testTag("sync_waiting"), style = textStyle)
            if (sync.refusedCount > 0) Text(stringResource(Res.string.sync_refused, sync.refusedCount), Modifier.testTag("sync_refused"), style = textStyle)
            if (photoCount > 0 && !arePhotosInTitle) Text(photosText, Modifier.testTag("sync_waiting_photos"), style = textStyle)
            Text(lastSyncedText(sync.lastSyncedAt), Modifier.testTag("sync_last"), style = textStyle)
            // Not known before the first sync.
            if (sync.lastSyncedAt != null) Text(lastCopyText(sync.lastCopyDate), Modifier.testTag("sync_last_copy"), style = textStyle)
            Text(sync.serverUrl.orEmpty(), Modifier.testTag("sync_server"), style = textStyle)
        }
    }
}

@PreviewLightDark
@Composable
private fun SyncStatusCardPreview() {
    val time = Instant.parse("2026-12-25T18:00:00Z")
    val sync = SyncState("https://kitchen.example.com", connectedAt = time, lastSyncedAt = time, lastCopyDate = LocalDate(2026, 12, 25))
    PreviewSurface {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SyncStatusCard(SyncUiState.Connected(sync))
            SyncStatusCard(SyncUiState.Connected(sync, Waiting(photosToSend = 3, needsWifi = true)))
            SyncStatusCard(SyncUiState.Connected(sync.copy(isSyncing = true, lastSyncedAt = null), Waiting(changes = 12, photosToGet = 40)))
            SyncStatusCard(SyncUiState.Connected(sync.copy(failure = SyncFailure.UNREACHABLE, refusedCount = 2), Waiting(changes = 3)))
        }
    }
}
