package io.buszi.kitchenlab.core.ui.component

import androidx.compose.foundation.layout.Row
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.PreviewLightDark
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.Res
import io.buszi.kitchenlab.core.ui.resources.ic_share
import io.buszi.kitchenlab.core.ui.resources.share_list
import io.buszi.kitchenlab.core.ui.share.listText
import io.buszi.kitchenlab.core.ui.share.rememberShareText
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * Sends a list to another app, such as Google Keep. Disabled if there is nothing in it.
 *
 * @param lines one for each item, from [io.buszi.kitchenlab.core.ui.share.listLine].
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ShareListButton(title: String, lines: List<String>, modifier: Modifier = Modifier) {
    val shareText = rememberShareText()
    IconButton(
        onClick = { shareText(title, listText(lines)) },
        shapes = IconButtonDefaults.shapes(),
        modifier = modifier.testTag("btn_share_list"),
        enabled = lines.isNotEmpty(),
    ) {
        Icon(painterResource(Res.drawable.ic_share), stringResource(Res.string.share_list))
    }
}

@PreviewLightDark
@Composable
private fun ShareListButtonPreview() {
    PreviewSurface {
        Row {
            ShareListButton("Friday pizza", listOf("Mozzarella – 320 g"))
            ShareListButton("Friday pizza", emptyList())
        }
    }
}
