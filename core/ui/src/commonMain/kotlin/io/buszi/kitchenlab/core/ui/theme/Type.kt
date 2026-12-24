package io.buszi.kitchenlab.core.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import io.buszi.kitchenlab.core.ui.resources.Res
import io.buszi.kitchenlab.core.ui.resources.plus_jakarta_sans
import org.jetbrains.compose.resources.Font

@Composable
private fun plusJakartaSans(weight: FontWeight) = Font(
    resource = Res.font.plus_jakarta_sans,
    weight = weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)),
)

@Composable
internal fun kitchenLabTypography(): Typography {
    val family = FontFamily(
        plusJakartaSans(FontWeight.Normal),
        plusJakartaSans(FontWeight.Medium),
        plusJakartaSans(FontWeight.SemiBold),
        plusJakartaSans(FontWeight.Bold),
    )
    return remember(family) { typographyOf(family) }
}

/** DESIGN.md section 3 sets eight styles; the rest keep Material's metrics with the app's font. */
private fun typographyOf(family: FontFamily): Typography {
    fun TextStyle.inFamily() = copy(fontFamily = family)
    return with(Typography()) {
        copy(
            displayLarge = displayLarge.inFamily(),
            displayMedium = displayMedium.inFamily(),
            displaySmall = displaySmall.inFamily(),
            headlineLarge = headlineLarge.inFamily().copy(fontSize = 32.sp, lineHeight = 40.sp, fontWeight = FontWeight.Bold),
            headlineMedium = headlineMedium.inFamily().copy(fontSize = 24.sp, lineHeight = 32.sp, fontWeight = FontWeight.Bold),
            headlineSmall = headlineSmall.inFamily(),
            titleLarge = titleLarge.inFamily().copy(fontSize = 20.sp, fontWeight = FontWeight.Bold),
            titleMedium = titleMedium.inFamily().copy(fontSize = 16.sp, fontWeight = FontWeight.SemiBold),
            titleSmall = titleSmall.inFamily(),
            bodyLarge = bodyLarge.inFamily().copy(fontSize = 16.sp, fontWeight = FontWeight.Normal),
            bodyMedium = bodyMedium.inFamily().copy(fontSize = 14.sp, fontWeight = FontWeight.Normal),
            bodySmall = bodySmall.inFamily(),
            labelLarge = labelLarge.inFamily().copy(fontSize = 14.sp, fontWeight = FontWeight.SemiBold),
            labelMedium = labelMedium.inFamily(),
            labelSmall = labelSmall.inFamily().copy(fontSize = 11.sp, fontWeight = FontWeight.Medium),
        )
    }
}
