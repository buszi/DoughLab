package io.buszi.kitchenlab.core.ui.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.model.result.CookingResult
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.Res
import io.buszi.kitchenlab.core.ui.resources.ic_star
import io.buszi.kitchenlab.core.ui.resources.ic_star_outline
import io.buszi.kitchenlab.core.ui.resources.result_rating_value
import io.buszi.kitchenlab.core.ui.theme.Spacing
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** Stars to tap. Tapping the chosen one again takes the rating away, since it is optional. */
@Composable
fun RatingInput(rating: Int?, onChange: (Int?) -> Unit, modifier: Modifier = Modifier) {
    Row(modifier.selectableGroup()) {
        for (value in CookingResult.RATINGS) {
            val isFilled = rating != null && value <= rating
            Box(
                modifier = Modifier
                    .size(Spacing.minTouchTarget)
                    .clip(CircleShape)
                    .selectable(selected = value == rating, role = Role.RadioButton) { onChange(value.takeIf { it != rating }) }
                    .testTag("rating_$value"),
                contentAlignment = Alignment.Center,
            ) {
                // The full star springs out of the empty one.
                val fill by animateFloatAsState(if (isFilled) 1f else 0f, MaterialTheme.motionScheme.fastSpatialSpec())
                Icon(
                    painter = painterResource(Res.drawable.ic_star_outline),
                    contentDescription = stringResource(Res.string.result_rating_value, value),
                    modifier = Modifier.size(36.dp),
                    tint = if (isFilled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Icon(
                    painter = painterResource(Res.drawable.ic_star),
                    contentDescription = null,
                    modifier = Modifier.size(36.dp).graphicsLayer {
                        scaleX = fill.coerceAtLeast(0f)
                        scaleY = fill.coerceAtLeast(0f)
                    },
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun RatingInputPreview() {
    PreviewSurface {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            for (rating in listOf(null, 3, 5)) RatingInput(rating, {})
        }
    }
}
