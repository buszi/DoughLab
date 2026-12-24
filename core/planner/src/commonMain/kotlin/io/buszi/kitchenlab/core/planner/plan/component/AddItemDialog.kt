package io.buszi.kitchenlab.core.planner.plan.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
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
import io.buszi.kitchenlab.core.planner.resources.Res
import io.buszi.kitchenlab.core.planner.resources.dialog_add
import io.buszi.kitchenlab.core.planner.resources.topping_amount
import io.buszi.kitchenlab.core.planner.resources.topping_dialog_title
import io.buszi.kitchenlab.core.planner.resources.topping_name
import io.buszi.kitchenlab.core.ui.component.KitchenLabDialog
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.ic_basket
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

/** @param onAdd receives 0 grams when no amount was given. */
@Composable
internal fun AddItemDialog(onAdd: (name: String, grams: Double) -> Unit, onDismiss: () -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }
    var amount by rememberSaveable { mutableStateOf("") }
    val grams = parseGrams(amount)

    KitchenLabDialog(
        icon = painterResource(CoreRes.drawable.ic_basket),
        title = stringResource(Res.string.topping_dialog_title),
        confirmText = stringResource(Res.string.dialog_add),
        confirmTag = "btn_confirm_topping",
        onConfirm = { if (grams != null) onAdd(name, grams) },
        onDismiss = onDismiss,
        canConfirm = name.isNotBlank() && grams != null,
    ) {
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
    }
}

/** Accepts a comma or a point. An empty amount is 0; null means it isn't a sensible weight. */
internal fun parseGrams(text: String): Double? =
    if (text.isBlank()) 0.0 else text.trim().replace(',', '.').toDoubleOrNull()?.takeIf { it in 0.0..100_000.0 }

@PreviewLightDark
@Composable
private fun AddItemDialogPreview() {
    PreviewSurface { AddItemDialog({ _, _ -> }, {}) }
}
