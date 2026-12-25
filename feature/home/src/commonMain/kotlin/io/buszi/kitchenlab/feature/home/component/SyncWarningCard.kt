package io.buszi.kitchenlab.feature.home.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.ui.component.ShapeIcon
import io.buszi.kitchenlab.core.ui.format.DateFormat
import io.buszi.kitchenlab.core.ui.format.rememberDateFormat
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.ic_cloud_off
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.core.ui.theme.tabular
import io.buszi.kitchenlab.feature.home.resources.Res
import io.buszi.kitchenlab.feature.home.resources.home_sync_check
import io.buszi.kitchenlab.feature.home.resources.home_sync_failed
import io.buszi.kitchenlab.feature.home.resources.home_sync_failed_since
import kotlin.time.Instant
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

/** Says that the user's server hasn't got anything for days. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun SyncWarningCard(failedSince: Instant, dates: DateFormat, onOpenSync: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.fillMaxWidth().testTag("home_sync_card"),
        shape = MaterialTheme.shapes.large,
        color = colors.errorContainer,
        contentColor = colors.onErrorContainer,
    ) {
        // Large text needs the whole width.
        FlowRow(
            modifier = Modifier.padding(Spacing.cardPadding),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            itemVerticalAlignment = Alignment.CenterVertically,
            maxItemsInEachRow = if (LocalDensity.current.fontScale > 1.3f) 1 else 2,
        ) {
            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                ShapeIcon(painterResource(CoreRes.drawable.ic_cloud_off), colors.error, colors.onError)
                Column {
                    Text(stringResource(Res.string.home_sync_failed), style = MaterialTheme.typography.titleMedium)
                    Text(stringResource(Res.string.home_sync_failed_since, dates.day(failedSince)), style = MaterialTheme.typography.bodyMedium.tabular())
                }
            }
            Button(
                onClick = onOpenSync,
                shapes = ButtonDefaults.shapes(),
                modifier = Modifier.heightIn(min = Spacing.minTouchTarget).testTag("home_sync_button"),
                colors = ButtonDefaults.buttonColors(colors.error, colors.onError),
            ) {
                Text(stringResource(Res.string.home_sync_check))
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun SyncWarningCardPreview() {
    PreviewSurface {
        Column(Modifier.padding(16.dp)) { SyncWarningCard(previewNow, rememberDateFormat(), onOpenSync = {}) }
    }
}
