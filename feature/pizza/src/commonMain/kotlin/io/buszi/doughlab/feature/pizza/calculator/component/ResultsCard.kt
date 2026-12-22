package io.buszi.doughlab.feature.pizza.calculator.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.buszi.doughlab.core.pizza.dough.DoughPortion
import io.buszi.doughlab.core.pizza.dough.PrefermentMode
import io.buszi.doughlab.core.pizza.napoletana.NapoletanaInput
import io.buszi.doughlab.core.ui.format.gramsText
import io.buszi.doughlab.core.ui.format.percentText
import io.buszi.doughlab.core.ui.preview.PreviewSurface
import io.buszi.doughlab.core.ui.theme.Spacing
import io.buszi.doughlab.core.ui.theme.tabular
import io.buszi.doughlab.feature.pizza.calculator.model.PizzaCalculatorUiState
import io.buszi.doughlab.feature.pizza.calculator.model.PizzaConfig
import io.buszi.doughlab.feature.pizza.calculator.model.PizzaStyle
import io.buszi.doughlab.feature.pizza.calculator.previewState
import io.buszi.doughlab.feature.pizza.resources.Res
import io.buszi.doughlab.feature.pizza.resources.ball_count_and_weight
import io.buszi.doughlab.feature.pizza.resources.flour
import io.buszi.doughlab.feature.pizza.resources.olive_oil_short
import io.buszi.doughlab.feature.pizza.resources.pan_count
import io.buszi.doughlab.feature.pizza.resources.preferment_biga
import io.buszi.doughlab.feature.pizza.resources.result_final_dough
import io.buszi.doughlab.feature.pizza.resources.result_hide_biga
import io.buszi.doughlab.feature.pizza.resources.result_show_biga
import io.buszi.doughlab.feature.pizza.resources.result_total
import io.buszi.doughlab.feature.pizza.resources.salt
import io.buszi.doughlab.feature.pizza.resources.water
import io.buszi.doughlab.feature.pizza.resources.yeast
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/**
 * Live totals. With a biga it expands to show what goes in when.
 *
 * @param isDocked attached to the bottom edge of the screen, rather than a card of its own.
 */
@Composable
internal fun ResultsCard(uiState: PizzaCalculatorUiState, modifier: Modifier = Modifier, isDocked: Boolean = true) {
    var showsBiga by rememberSaveable { mutableStateOf(false) }
    val breakdown = uiState.breakdown
    val biga = breakdown.biga
    val insets = if (isDocked) {
        WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)
    } else {
        WindowInsets()
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = if (isDocked) RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp) else MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = if (isDocked) 8.dp else 0.dp,
    ) {
        Column(
            modifier = Modifier
                .windowInsetsPadding(insets)
                .padding(Spacing.cardPadding),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(stringResource(Res.string.result_total), style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = batchText(uiState.config),
                        modifier = Modifier.testTag("result_batch"),
                        style = MaterialTheme.typography.bodyMedium.tabular(),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    text = gramsText(breakdown.total.totalGrams),
                    modifier = Modifier.testTag("result_total_dough_weight"),
                    style = MaterialTheme.typography.headlineMedium.tabular(),
                )
            }
            Row {
                for (amount in amounts(breakdown.total)) Total(amount, breakdown.total.flourGrams)
            }
            if (biga != null) {
                if (showsBiga) BigaTable(biga, breakdown.finalDough)
                TextButton(
                    onClick = { showsBiga = !showsBiga },
                    modifier = Modifier.fillMaxWidth().heightIn(min = Spacing.minTouchTarget).testTag("btn_biga_split"),
                ) {
                    Text(stringResource(if (showsBiga) Res.string.result_hide_biga else Res.string.result_show_biga))
                }
            }
        }
    }
}

@Composable
internal fun batchText(config: PizzaConfig): String = when (config.style) {
    PizzaStyle.NAPOLETANA -> config.napoletana.run {
        pluralStringResource(Res.plurals.ball_count_and_weight, ballCount, ballCount, gramsText(ballWeightGrams.toDouble()))
    }
    PizzaStyle.TEGLIA -> config.teglia.pans.size.let { pluralStringResource(Res.plurals.pan_count, it, it) }
}

private class Amount(val label: StringResource, val tag: String, val grams: Double)

private fun amounts(portion: DoughPortion): List<Amount> = listOfNotNull(
    Amount(Res.string.flour, "flour", portion.flourGrams),
    Amount(Res.string.water, "water", portion.waterGrams),
    Amount(Res.string.olive_oil_short, "oil", portion.oilGrams).takeIf { it.grams > 0 },
    Amount(Res.string.salt, "salt", portion.saltGrams),
    Amount(Res.string.yeast, "yeast", portion.yeastGrams),
)

@Composable
private fun RowScope.Total(amount: Amount, flourGrams: Double) {
    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = stringResource(amount.label),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
        Text(
            text = gramsText(amount.grams),
            modifier = Modifier.testTag("result_${amount.tag}_grams"),
            style = MaterialTheme.typography.titleMedium.tabular(),
            maxLines = 1,
            autoSize = TextAutoSize.StepBased(minFontSize = 10.sp, maxFontSize = 16.sp, stepSize = 1.sp),
        )
        Text(
            text = percentText(amount.grams / flourGrams * 100, decimals = 2),
            style = MaterialTheme.typography.labelSmall.tabular(),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
    }
}

@Composable
private fun BigaTable(biga: DoughPortion, finalDough: DoughPortion) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        TableRow(
            label = "",
            biga = stringResource(Res.string.preferment_biga),
            finalDough = stringResource(Res.string.result_final_dough),
            testTag = "header",
        )
        amounts(biga).zip(amounts(finalDough)).forEach { (inBiga, inFinalDough) ->
            TableRow(
                label = stringResource(inBiga.label),
                biga = gramsOrDash(inBiga.grams),
                finalDough = gramsOrDash(inFinalDough.grams),
                testTag = inBiga.tag,
            )
        }
    }
}

@Composable
private fun gramsOrDash(grams: Double): String = if (grams < 0.05) "–" else gramsText(grams)

@Composable
private fun TableRow(label: String, biga: String, finalDough: String, testTag: String) {
    val style = MaterialTheme.typography.labelLarge.tabular()
    Row {
        Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
        Text(biga, Modifier.weight(1f).testTag("biga_$testTag"), textAlign = TextAlign.End, style = style)
        Text(finalDough, Modifier.weight(1f).testTag("final_dough_$testTag"), textAlign = TextAlign.End, style = style)
    }
}

@PreviewLightDark
@Composable
private fun ResultsCardPreview() {
    val biga = NapoletanaInput(prefermentMode = PrefermentMode.BIGA, bigaFlourPercent = 80.0)
    PreviewSurface {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            ResultsCard(previewState(PizzaConfig(PizzaStyle.NAPOLETANA, biga)))
            ResultsCard(previewState(PizzaConfig(PizzaStyle.TEGLIA)))
        }
    }
}

@PreviewLightDark
@Composable
private fun BigaTablePreview() {
    val breakdown = PizzaConfig(
        style = PizzaStyle.NAPOLETANA,
        napoletana = NapoletanaInput(prefermentMode = PrefermentMode.BIGA, bigaFlourPercent = 80.0),
    ).calculate()
    PreviewSurface { BigaTable(breakdown.biga!!, breakdown.finalDough) }
}
