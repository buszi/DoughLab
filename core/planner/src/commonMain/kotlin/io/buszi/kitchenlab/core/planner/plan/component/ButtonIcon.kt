package io.buszi.kitchenlab.core.planner.plan.component

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.planner.resources.Res
import io.buszi.kitchenlab.core.planner.resources.ic_bake
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

/** The icon before a button's text. */
@Composable
internal fun ButtonIcon(icon: DrawableResource) {
    Icon(painterResource(icon), contentDescription = null, Modifier.padding(end = ButtonDefaults.IconSpacing).size(20.dp))
}

@PreviewLightDark
@Composable
private fun ButtonIconPreview() {
    PreviewSurface {
        Button({}, Modifier.padding(16.dp)) {
            ButtonIcon(Res.drawable.ic_bake)
            Text("Start baking")
        }
    }
}
