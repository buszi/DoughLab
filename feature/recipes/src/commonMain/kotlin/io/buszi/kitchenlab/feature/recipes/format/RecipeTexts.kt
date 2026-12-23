package io.buszi.kitchenlab.feature.recipes.format

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.recipe.model.ScalableText
import io.buszi.kitchenlab.core.recipe.model.TextPart
import io.buszi.kitchenlab.core.recipe.scaling.DisplayAmount
import io.buszi.kitchenlab.core.recipe.scaling.rounded
import io.buszi.kitchenlab.core.recipe.text.AmountRecognizer.recognize
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.amount_about
import org.jetbrains.compose.resources.stringResource

/** Like [amountText], but says "about 13" if something that is counted has been rounded. */
@Composable
internal fun approximateText(amount: DisplayAmount): String {
    val text = amountText(amount)
    return if (amount.isApproximate) stringResource(Res.string.amount_about, text) else text
}

/** With some amounts in bold: those that were scaled, unless [isBold] says otherwise. The others look the way they were typed. */
@Composable
internal fun annotatedText(text: ScalableText, isBold: (TextPart.Measured) -> Boolean = { it.written == null }): AnnotatedString {
    val parts = text.parts.map { part -> partText(part) to (part is TextPart.Measured && isBold(part)) }
    return buildAnnotatedString {
        for ((partText, isPartBold) in parts) {
            if (isPartBold) withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(partText) } else append(partText)
        }
    }
}

@Composable
internal fun plainText(text: ScalableText): String = text.parts.map { partText(it) }.joinToString("")

@Composable
private fun partText(part: TextPart): String = when (part) {
    is TextPart.Plain -> part.text
    is TextPart.Measured -> part.written ?: amountText(part.amount.rounded())
}

@PreviewLightDark
@Composable
private fun AnnotatedTextPreview() {
    PreviewSurface {
        Column(Modifier.padding(16.dp)) {
            Text(annotatedText(recognize("Bring 1.3 l of stock to a boil.")))
            Text(annotatedText(recognize("Bring 1.3 l of stock to a boil.").scaled(1.6)))
            Text(annotatedText(recognize("Bring 1.3 l of stock to a boil."), isBold = { it.scales }))
        }
    }
}
