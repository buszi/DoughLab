package io.buszi.kitchenlab.core.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.model.result.CookingResult
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.Res
import io.buszi.kitchenlab.core.ui.resources.ic_star
import io.buszi.kitchenlab.core.ui.resources.ic_star_outline
import io.buszi.kitchenlab.core.ui.resources.result_rating_value
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** A rating to read. To choose one, use [RatingInput]. */
@Composable
fun RatingStars(rating: Int, modifier: Modifier = Modifier) {
    val description = stringResource(Res.string.result_rating_value, rating)
    Row(modifier.semantics(mergeDescendants = true) { contentDescription = description }) {
        for (value in CookingResult.RATINGS) {
            Icon(
                painter = painterResource(if (value <= rating) Res.drawable.ic_star else Res.drawable.ic_star_outline),
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = if (value <= rating) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun RatingStarsPreview() {
    PreviewSurface {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            for (rating in CookingResult.RATINGS) RatingStars(rating)
        }
    }
}
