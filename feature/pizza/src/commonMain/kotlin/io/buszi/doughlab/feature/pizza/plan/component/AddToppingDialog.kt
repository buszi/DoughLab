package io.buszi.doughlab.feature.pizza.plan.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.doughlab.core.ui.preview.PreviewSurface
import io.buszi.doughlab.core.ui.testing.exposeTestTags
import io.buszi.doughlab.feature.pizza.resources.Res
import io.buszi.doughlab.feature.pizza.resources.dialog_add
import io.buszi.doughlab.feature.pizza.resources.dialog_cancel
import io.buszi.doughlab.feature.pizza.resources.topping_amount
import io.buszi.doughlab.feature.pizza.resources.topping_dialog_title
import io.buszi.doughlab.feature.pizza.resources.topping_name
import org.jetbrains.compose.resources.stringResource

/** @param onAdd receives 0 grams when no amount was given. */
@Composable
internal fun AddToppingDialog(onAdd: (name: String, grams: Double) -> Unit, onDismiss: () -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }
    var amount by rememberSaveable { mutableStateOf("") }
    val grams = parseGrams(amount)

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.exposeTestTags(),
        title = { Text(stringResource(Res.string.topping_dialog_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    modifier = Modifier.fillMaxWidth().testTag("input_topping_name"),
                    label = { Text(stringResource(Res.string.topping_name)) },
                    keyboardOptions = KeyboardOptions(KeyboardCapitalization.Sentences, imeAction = ImeAction.Next),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    modifier = Modifier.fillMaxWidth().testTag("input_topping_grams"),
                    label = { Text(stringResource(Res.string.topping_amount)) },
                    isError = grams == null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
                    singleLine = true,
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { if (grams != null) onAdd(name, grams) },
                modifier = Modifier.testTag("btn_confirm_topping"),
                enabled = name.isNotBlank() && grams != null,
            ) {
                Text(stringResource(Res.string.dialog_add))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.testTag("btn_cancel")) {
                Text(stringResource(Res.string.dialog_cancel))
            }
        },
    )
}

/** Accepts a comma or a point. An empty amount is 0; null means it isn't a sensible weight. */
internal fun parseGrams(text: String): Double? =
    if (text.isBlank()) 0.0 else text.trim().replace(',', '.').toDoubleOrNull()?.takeIf { it in 0.0..100_000.0 }

@PreviewLightDark
@Composable
private fun AddToppingDialogPreview() {
    PreviewSurface { AddToppingDialog({ _, _ -> }, {}) }
}
