package io.buszi.kitchenlab.core.planner.calculator.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.math.yeast.FermentationProfile
import io.buszi.kitchenlab.core.planner.resources.Res
import io.buszi.kitchenlab.core.planner.resources.ic_cold
import io.buszi.kitchenlab.core.planner.resources.ic_proof
import io.buszi.kitchenlab.core.planner.resources.ic_rise
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface

/** How the time between kneading and baking is divided: warm, cold and warm again. */
@Composable
internal fun FermentationBar(profile: FermentationProfile, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    ProportionBar(
        parts = listOf(
            BarPart("first_rise", profile.firstRiseHours, colors.tertiaryContainer, colors.onTertiaryContainer, Res.drawable.ic_rise),
            BarPart("fridge", profile.coldHours, colors.secondaryContainer, colors.onSecondaryContainer, Res.drawable.ic_cold),
            BarPart("final_rise", profile.finalRiseHours, colors.tertiaryContainer, colors.onTertiaryContainer, Res.drawable.ic_proof),
        ),
        height = 36.dp,
        modifier = modifier,
    )
}

@PreviewLightDark
@Composable
private fun FermentationBarPreview() {
    PreviewSurface {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            FermentationBar(FermentationProfile(24.0, firstRiseHours = 2.0, finalRiseHours = 4.0))
            FermentationBar(FermentationProfile(6.0, firstRiseHours = 2.0, finalRiseHours = 4.0))
        }
    }
}
