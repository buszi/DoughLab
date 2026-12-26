package io.buszi.kitchenlab.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import io.buszi.kitchenlab.core.sync.SyncFailure
import io.buszi.kitchenlab.core.sync.SyncState
import io.buszi.kitchenlab.core.ui.component.ListSegment
import io.buszi.kitchenlab.core.ui.component.SegmentedList
import io.buszi.kitchenlab.core.ui.component.ShapeIcon
import io.buszi.kitchenlab.core.ui.navigation.growsInto
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.ic_cloud_off
import io.buszi.kitchenlab.core.ui.resources.ic_delete
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.core.ui.theme.tabular
import io.buszi.kitchenlab.feature.settings.resources.Res
import io.buszi.kitchenlab.feature.settings.resources.ic_cloud_sync
import io.buszi.kitchenlab.feature.settings.resources.ic_info
import io.buszi.kitchenlab.feature.settings.resources.settings_sync
import io.buszi.kitchenlab.feature.settings.resources.settings_sync_off
import io.buszi.kitchenlab.feature.settings.resources.settings_title
import io.buszi.kitchenlab.feature.settings.resources.settings_trash
import io.buszi.kitchenlab.feature.settings.resources.settings_trash_text
import io.buszi.kitchenlab.feature.settings.resources.settings_version
import io.buszi.kitchenlab.feature.settings.resources.sync_failed
import io.buszi.kitchenlab.feature.settings.sync.component.lastSyncedText
import kotlin.time.Instant
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

@Composable
internal fun SettingsContent(sync: SyncState, versionName: String, onOpen: (route: NavKey) -> Unit, onBack: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val hasFailed = sync.failure != null
    SettingsPage(stringResource(Res.string.settings_title), "settings_screen", onBack, modifier) {
        SegmentedList {
            ListSegment(0, 3, Modifier.growsInto(SyncRoute).testTag("settings_sync"), onClick = { onOpen(SyncRoute) }) {
                SettingRow(
                    icon = if (hasFailed) CoreRes.drawable.ic_cloud_off else Res.drawable.ic_cloud_sync,
                    color = if (hasFailed) colors.errorContainer else colors.primaryContainer,
                    tint = if (hasFailed) colors.onErrorContainer else colors.onPrimaryContainer,
                    title = stringResource(Res.string.settings_sync),
                    text = when {
                        sync.serverUrl == null -> stringResource(Res.string.settings_sync_off)
                        hasFailed -> stringResource(Res.string.sync_failed)
                        else -> lastSyncedText(sync.lastSyncedAt)
                    },
                    textTag = "settings_sync_status",
                )
            }
            ListSegment(1, 3, Modifier.growsInto(TrashRoute).testTag("settings_trash"), onClick = { onOpen(TrashRoute) }) {
                SettingRow(CoreRes.drawable.ic_delete, colors.tertiaryContainer, colors.onTertiaryContainer, stringResource(Res.string.settings_trash), stringResource(Res.string.settings_trash_text), "settings_trash_text")
            }
            ListSegment(2, 3) {
                SettingRow(Res.drawable.ic_info, colors.secondaryContainer, colors.onSecondaryContainer, stringResource(Res.string.settings_version), versionName, "settings_version")
            }
        }
    }
}

@Composable
private fun SettingRow(icon: DrawableResource, color: Color, tint: Color, title: String, text: String, textTag: String) {
    Row(Modifier.padding(Spacing.cardPadding), horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
        ShapeIcon(painterResource(icon), color, tint)
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(text, Modifier.testTag(textTag), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium.tabular())
        }
    }
}

@PreviewLightDark
@Composable
private fun SettingsPreview() {
    PreviewSurface { SettingsContent(SyncState(), "2.6.0", {}, {}) }
}

@PreviewLightDark
@Composable
private fun SettingsFailedPreview() {
    val time = Instant.parse("2026-12-25T18:00:00Z")
    PreviewSurface { SettingsContent(SyncState("https://example.com", connectedAt = time, failure = SyncFailure.UNREACHABLE), "2.6.0", {}, {}) }
}
