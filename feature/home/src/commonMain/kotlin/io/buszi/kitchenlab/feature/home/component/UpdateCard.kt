package io.buszi.kitchenlab.feature.home.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.model.update.AppUpdate
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.core.ui.theme.tabular
import io.buszi.kitchenlab.feature.home.resources.Res
import io.buszi.kitchenlab.feature.home.resources.home_update_action
import io.buszi.kitchenlab.feature.home.resources.home_update_available
import io.buszi.kitchenlab.feature.home.resources.home_update_downloading
import io.buszi.kitchenlab.feature.home.resources.home_update_title
import org.jetbrains.compose.resources.stringResource

/** Offers a newer version of the app. The download's progress is in Android's notification. */
@Composable
internal fun UpdateCard(update: AppUpdate, onUpdateClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth().testTag("home_update_card"),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
    ) {
        Row(
            modifier = Modifier.padding(Spacing.cardPadding),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = stringResource(Res.string.home_update_title, update.versionName),
                    style = MaterialTheme.typography.titleMedium.tabular(),
                )
                Text(
                    text = stringResource(
                        if (update.isDownloading) Res.string.home_update_downloading else Res.string.home_update_available,
                    ),
                    modifier = Modifier.testTag("home_update_status"),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            Button(
                onClick = onUpdateClick,
                modifier = Modifier.heightIn(min = 48.dp).testTag("home_update_button"),
                enabled = !update.isDownloading,
            ) {
                Text(stringResource(Res.string.home_update_action))
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun UpdateCardPreview() {
    PreviewSurface {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            UpdateCard(AppUpdate("1.0.12"), onUpdateClick = {})
            UpdateCard(AppUpdate("1.0.12", isDownloading = true), onUpdateClick = {})
        }
    }
}
