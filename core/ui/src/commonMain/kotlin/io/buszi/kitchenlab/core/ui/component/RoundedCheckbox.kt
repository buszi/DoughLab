package io.buszi.kitchenlab.core.ui.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.Res
import io.buszi.kitchenlab.core.ui.resources.ic_check
import org.jetbrains.compose.resources.painterResource

/** Visual only: the whole row is the toggle. */
@Composable
fun RoundedCheckbox(checked: Boolean) {
    val shape = RoundedCornerShape(8.dp)
    val motion = MaterialTheme.motionScheme
    val tick by animateFloatAsState(if (checked) 1f else 0f, motion.fastSpatialSpec())
    val fill by animateColorAsState(if (checked) MaterialTheme.colorScheme.secondary else Color.Transparent, motion.fastEffectsSpec())
    val outline by animateColorAsState(if (checked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline, motion.fastEffectsSpec())
    Box(
        modifier = Modifier.size(24.dp).background(fill, shape).border(2.dp, outline, shape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(Res.drawable.ic_check),
            contentDescription = null,
            modifier = Modifier.size(18.dp).graphicsLayer {
                scaleX = tick
                scaleY = tick
            },
            tint = MaterialTheme.colorScheme.onSecondary,
        )
    }
}

@PreviewLightDark
@Composable
private fun RoundedCheckboxPreview() {
    PreviewSurface {
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            RoundedCheckbox(checked = false)
            RoundedCheckbox(checked = true)
        }
    }
}
