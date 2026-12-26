package io.buszi.kitchenlab.feature.settings.sync

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.sync.SyncState
import io.buszi.kitchenlab.core.sync.Waiting
import io.buszi.kitchenlab.core.ui.component.KitchenLabDialog
import io.buszi.kitchenlab.core.ui.component.ShapeIcon
import io.buszi.kitchenlab.core.ui.component.Unfold
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.ic_cloud_off
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.feature.settings.SettingsPage
import io.buszi.kitchenlab.feature.settings.component.WarningCard
import io.buszi.kitchenlab.feature.settings.resources.Res
import io.buszi.kitchenlab.feature.settings.resources.ic_cloud_sync
import io.buszi.kitchenlab.feature.settings.resources.settings_sync
import io.buszi.kitchenlab.feature.settings.resources.sync_copy_overdue
import io.buszi.kitchenlab.feature.settings.resources.sync_disconnect
import io.buszi.kitchenlab.feature.settings.resources.sync_disconnect_text
import io.buszi.kitchenlab.feature.settings.resources.sync_disconnect_title
import io.buszi.kitchenlab.feature.settings.resources.sync_get_photos
import io.buszi.kitchenlab.feature.settings.resources.sync_intro
import io.buszi.kitchenlab.feature.settings.resources.sync_intro_title
import io.buszi.kitchenlab.feature.settings.resources.sync_now
import io.buszi.kitchenlab.feature.settings.resources.sync_send_photos
import io.buszi.kitchenlab.feature.settings.sync.component.ConnectForm
import io.buszi.kitchenlab.feature.settings.sync.component.SyncStatusCard
import io.buszi.kitchenlab.feature.settings.sync.model.SyncUiState
import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

/** Connects the user's own server, or shows how syncing with it goes. */
@Composable
internal fun SyncContent(uiState: SyncUiState, onEvent: (SyncEvent) -> Unit, onBack: () -> Unit, modifier: Modifier = Modifier) {
    SettingsPage(stringResource(Res.string.settings_sync), "sync_screen", onBack, modifier) {
        when (uiState) {
            is SyncUiState.Disconnected -> {
                Intro()
                ConnectForm(uiState, onConnect = { url, key -> onEvent(SyncEvent.Connect(url, key)) })
            }
            is SyncUiState.Connected -> {
                SyncStatusCard(uiState)
                if (uiState.isCopyOverdue) WarningCard(stringResource(Res.string.sync_copy_overdue), Modifier.testTag("sync_copy_overdue"))
                Actions(uiState, onEvent)
            }
        }
    }
}

@Composable
private fun Intro() {
    val colors = MaterialTheme.colorScheme
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
        ShapeIcon(painterResource(Res.drawable.ic_cloud_sync), colors.primaryContainer, colors.onPrimaryContainer, size = 56.dp)
        Text(stringResource(Res.string.sync_intro_title), style = MaterialTheme.typography.titleLarge)
    }
    Text(stringResource(Res.string.sync_intro), color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodyLarge)
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun Actions(uiState: SyncUiState.Connected, onEvent: (SyncEvent) -> Unit) {
    var isAsking by rememberSaveable { mutableStateOf(false) }
    val isSyncing = uiState.sync.isSyncing
    val waiting = uiState.waiting
    Column(Modifier.fillMaxWidth(), Arrangement.spacedBy(8.dp), Alignment.CenterHorizontally) {
        Unfold(waiting.photos > 0 && waiting.needsWifi) {
            FilledTonalButton(
                onClick = { onEvent(SyncEvent.SyncPhotosNow) },
                shapes = ButtonDefaults.shapes(),
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag("btn_sync_photos_now"),
                enabled = !isSyncing,
            ) {
                Text(stringResource(if (waiting.photosToSend > 0) Res.string.sync_send_photos else Res.string.sync_get_photos))
            }
        }
        Button({ onEvent(SyncEvent.SyncNow) }, ButtonDefaults.shapes(), Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag("btn_sync_now"), enabled = !isSyncing) {
            Text(stringResource(Res.string.sync_now))
        }
        TextButton({ isAsking = true }, ButtonDefaults.shapes(), Modifier.heightIn(min = Spacing.minTouchTarget).testTag("btn_sync_disconnect")) {
            Text(stringResource(Res.string.sync_disconnect))
        }
    }
    if (isAsking) {
        KitchenLabDialog(
            icon = painterResource(CoreRes.drawable.ic_cloud_off),
            title = stringResource(Res.string.sync_disconnect_title),
            confirmText = stringResource(Res.string.sync_disconnect),
            confirmTag = "btn_confirm_disconnect",
            onConfirm = {
                isAsking = false
                onEvent(SyncEvent.Disconnect)
            },
            onDismiss = { isAsking = false },
        ) {
            Text(stringResource(Res.string.sync_disconnect_text))
        }
    }
}

@PreviewLightDark
@Composable
private fun SyncDisconnectedPreview() {
    PreviewSurface { SyncContent(SyncUiState.Disconnected(), {}, {}) }
}

@PreviewLightDark
@Composable
private fun SyncConnectedPreview() {
    val time = Instant.parse("2026-12-25T18:00:00Z")
    val sync = SyncState("https://kitchen.example.com", connectedAt = time, lastSyncedAt = time)
    PreviewSurface { SyncContent(SyncUiState.Connected(sync, Waiting(photosToSend = 3, needsWifi = true)), {}, {}) }
}

@PreviewLightDark
@Composable
private fun SyncCopyOverduePreview() {
    val time = Instant.parse("2026-12-25T18:00:00Z")
    val sync = SyncState("https://kitchen.example.com", connectedAt = time, lastSyncedAt = time, lastCopyDate = LocalDate(2026, 12, 20))
    PreviewSurface { SyncContent(SyncUiState.Connected(sync, isCopyOverdue = true), {}, {}) }
}
