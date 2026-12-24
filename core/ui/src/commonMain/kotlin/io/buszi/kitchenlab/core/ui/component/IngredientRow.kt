package io.buszi.kitchenlab.core.ui.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.Res
import io.buszi.kitchenlab.core.ui.resources.ic_flour
import io.buszi.kitchenlab.core.ui.resources.ic_herb
import io.buszi.kitchenlab.core.ui.resources.ic_salt
import io.buszi.kitchenlab.core.ui.theme.PillShape
import io.buszi.kitchenlab.core.ui.theme.tabular
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

/**
 * @param amount formatted weight, e.g. "630 g".
 * @param onCheckedChange null for a plain row that can't be ticked.
 * @param supportingText small second line, e.g. "for 4 pizzas".
 * @param amountModifier for the amount alone, such as its test tag.
 * @param label shown under the other texts.
 * @param icon what kind of ingredient it is.
 * @param contentPadding inside of what can be tapped.
 * @param bakersPercentage formatted baker's percentage, or null to hide the pill.
 */
@Composable
fun IngredientRow(
    name: String,
    amount: String,
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    supportingText: String? = null,
    bakersPercentage: String? = null,
    amountModifier: Modifier = Modifier,
    label: (@Composable () -> Unit)? = null,
    icon: DrawableResource? = null,
    contentPadding: PaddingValues = PaddingValues(vertical = 8.dp),
) {
    val alpha by animateFloatAsState(if (checked) 0.7f else 1f, MaterialTheme.motionScheme.defaultEffectsSpec())
    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onCheckedChange == null) {
                    Modifier
                } else {
                    Modifier.toggleable(value = checked, role = Role.Checkbox, onValueChange = onCheckedChange)
                },
            )
            .heightIn(min = 52.dp)
            .padding(contentPadding)
            .graphicsLayer { this.alpha = alpha },
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onCheckedChange != null) RoundedCheckbox(checked)
        if (icon != null) IngredientIcon(icon)
        Column(Modifier.weight(1f)) {
            Text(
                text = name,
                style = MaterialTheme.typography.bodyLarge,
                textDecoration = if (checked) TextDecoration.LineThrough else null,
            )
            if (supportingText != null) {
                Text(
                    text = supportingText,
                    style = MaterialTheme.typography.bodyMedium.tabular(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            label?.invoke()
        }
        if (bakersPercentage != null) {
            Text(
                text = bakersPercentage,
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh, PillShape)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                style = MaterialTheme.typography.labelSmall.tabular(),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        RollingText(
            text = amount,
            // Words instead of a number can be long, and the name needs space too.
            modifier = amountModifier.widthIn(max = 160.dp),
            style = MaterialTheme.typography.labelLarge.tabular().copy(fontWeight = FontWeight.Bold),
            textAlign = TextAlign.End,
        )
    }
}

@Composable
private fun IngredientIcon(icon: DrawableResource) {
    Box(Modifier.size(36.dp).background(MaterialTheme.colorScheme.surfaceContainerHigh, CircleShape), contentAlignment = Alignment.Center) {
        Icon(painterResource(icon), contentDescription = null, Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary)
    }
}

@PreviewLightDark
@Composable
private fun IngredientRowPreview() {
    PreviewSurface {
        Column(Modifier.padding(horizontal = 16.dp)) {
            IngredientRow(name = "Flour", amount = "619 g", bakersPercentage = "100%", checked = false, onCheckedChange = null, icon = Res.drawable.ic_flour)
            IngredientRow(name = "Salt", amount = "17.3 g", bakersPercentage = "2.8%", checked = true, onCheckedChange = {}, icon = Res.drawable.ic_salt)
            IngredientRow(name = "Fresh basil", amount = "8 g", checked = false, onCheckedChange = {}, supportingText = "for 4 pizzas", icon = Res.drawable.ic_herb)
        }
    }
}
