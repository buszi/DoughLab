package io.buszi.kitchenlab.feature.settings.sync.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.sync.SyncFailure
import io.buszi.kitchenlab.core.ui.component.Unfold
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.feature.settings.resources.Res
import io.buszi.kitchenlab.feature.settings.resources.sync_address
import io.buszi.kitchenlab.feature.settings.resources.sync_address_invalid
import io.buszi.kitchenlab.feature.settings.resources.sync_connect
import io.buszi.kitchenlab.feature.settings.resources.sync_connecting
import io.buszi.kitchenlab.feature.settings.resources.sync_key
import io.buszi.kitchenlab.feature.settings.resources.sync_key_hint
import io.buszi.kitchenlab.feature.settings.sync.model.SyncUiState
import org.jetbrains.compose.resources.stringResource

/** Asks for the server's address and key. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun ConnectForm(uiState: SyncUiState.Disconnected, onConnect: (url: String, key: String) -> Unit, modifier: Modifier = Modifier) {
    val url = rememberTextFieldState()
    // Not saveable, so that Android never writes the key anywhere.
    val key = remember { TextFieldState() }
    val canConnect = url.text.isNotBlank() && key.text.isNotBlank() && !uiState.isConnecting
    val connect = { if (canConnect) onConnect(url.text.toString(), key.text.toString()) }

    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
            state = url,
            modifier = Modifier.fillMaxWidth().testTag("input_sync_address"),
            label = { Text(stringResource(Res.string.sync_address)) },
            supportingText = if (uiState.isAddressInvalid) {
                { Text(stringResource(Res.string.sync_address_invalid), Modifier.testTag("error_sync_address")) }
            } else {
                null
            },
            isError = uiState.isAddressInvalid,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Next),
            lineLimits = TextFieldLineLimits.SingleLine,
        )
        OutlinedSecureTextField(
            state = key,
            modifier = Modifier.fillMaxWidth().testTag("input_sync_key"),
            label = { Text(stringResource(Res.string.sync_key)) },
            supportingText = { Text(stringResource(Res.string.sync_key_hint)) },
            isError = uiState.failure == SyncFailure.WRONG_KEY,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
            onKeyboardAction = { connect() },
        )
        Unfold(uiState.failure != null) {
            Text(
                text = uiState.failure?.let { failureText(it) }.orEmpty(),
                modifier = Modifier.padding(bottom = 4.dp).testTag("error_sync_connect").semantics { liveRegion = LiveRegionMode.Polite },
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        Button(connect, ButtonDefaults.shapes(), Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag("btn_sync_connect"), enabled = canConnect) {
            Text(stringResource(if (uiState.isConnecting) Res.string.sync_connecting else Res.string.sync_connect))
        }
    }
}

@PreviewLightDark
@Composable
private fun ConnectFormPreview() {
    PreviewSurface {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(24.dp)) {
            ConnectForm(SyncUiState.Disconnected(isAddressInvalid = true), { _, _ -> })
            ConnectForm(SyncUiState.Disconnected(failure = SyncFailure.WRONG_KEY), { _, _ -> })
        }
    }
}
