package io.buszi.kitchenlab.core.ui.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.Res
import io.buszi.kitchenlab.core.ui.resources.ic_add
import io.buszi.kitchenlab.core.ui.resources.ic_remove
import io.buszi.kitchenlab.core.ui.resources.stepper_decrease
import io.buszi.kitchenlab.core.ui.resources.stepper_increase
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.core.ui.theme.tabular
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * @param value formatted value including its unit, e.g. "260 g".
 * @param testTag prefix for the `_minus`, `_value` and `_plus` tags.
 * @param onValueClick lets the user type the value, or null if it can only be stepped.
 */
@Composable
fun TactileStepperCard(
    label: String,
    value: String,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
    decreaseEnabled: Boolean = true,
    increaseEnabled: Boolean = true,
    onValueClick: (() -> Unit)? = null,
) {
    Surface(
        modifier = modifier.testTag(testTag),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        // Narrower side padding than other cards: two of these share a row on phones.
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = Spacing.cardPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                StepButton(
                    icon = Res.drawable.ic_remove,
                    description = stringResource(Res.string.stepper_decrease, label),
                    enabled = decreaseEnabled,
                    onClick = onDecrease,
                    testTag = "${testTag}_minus",
                )
                Text(
                    text = value,
                    modifier = Modifier
                        .weight(1f)
                        .then(
                            if (onValueClick == null) {
                                Modifier
                            } else {
                                Modifier
                                    .clip(MaterialTheme.shapes.small)
                                    .clickable(role = Role.Button, onClick = onValueClick)
                                    .heightIn(min = Spacing.minTouchTarget)
                                    .wrapContentHeight()
                            },
                        )
                        .padding(horizontal = 4.dp)
                        .testTag("${testTag}_value"),
                    style = MaterialTheme.typography.headlineMedium.tabular(),
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    autoSize = TextAutoSize.StepBased(minFontSize = 12.sp, maxFontSize = 24.sp, stepSize = 1.sp),
                )
                StepButton(
                    icon = Res.drawable.ic_add,
                    description = stringResource(Res.string.stepper_increase, label),
                    enabled = increaseEnabled,
                    onClick = onIncrease,
                    testTag = "${testTag}_plus",
                )
            }
        }
    }
}

@Composable
private fun StepButton(
    icon: DrawableResource,
    description: String,
    enabled: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    FilledTonalIconButton(
        onClick = onClick,
        modifier = Modifier.size(Spacing.minTouchTarget).testTag(testTag),
        enabled = enabled,
        colors = IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
    ) {
        Icon(painterResource(icon), contentDescription = description)
    }
}

@PreviewLightDark
@Composable
private fun TactileStepperCardPreview() {
    PreviewSurface {
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TactileStepperCard(
                label = "Ball count",
                value = "1",
                onDecrease = {},
                onIncrease = {},
                testTag = "count",
                modifier = Modifier.weight(1f),
                decreaseEnabled = false,
            )
            TactileStepperCard(
                label = "Ball weight",
                value = "260 g",
                onDecrease = {},
                onIncrease = {},
                testTag = "weight",
                modifier = Modifier.weight(1f),
            )
        }
    }
}
