package io.buszi.kitchenlab.feature.recipes.list.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.database.repository.RecipeTag
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.ic_close
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.feature.recipes.component.TagChip
import io.buszi.kitchenlab.feature.recipes.component.sampleTags
import io.buszi.kitchenlab.feature.recipes.format.tagName
import io.buszi.kitchenlab.feature.recipes.look.icon
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.recipes_clear_tags
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

/**
 * Chips in one scrolling row. The button that clears them doesn't scroll, so it also shows that some are chosen when they
 * are out of sight. Built-in tags are tagged `filter_tag_<key>` and the user's own `filter_tag_own_<number>`.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun TagFilter(
    tags: List<RecipeTag>,
    chosenIds: Set<String>,
    onChange: (tagId: String, isChosen: Boolean) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val motion = MaterialTheme.motionScheme
    val own = tags.filterIsInstance<RecipeTag.Own>()
    Row(modifier.fillMaxWidth().testTag("tag_filter"), verticalAlignment = Alignment.CenterVertically) {
        AnimatedVisibility(
            visible = chosenIds.isNotEmpty(),
            enter = expandHorizontally(motion.defaultSpatialSpec()) + fadeIn(motion.defaultEffectsSpec()),
            exit = shrinkHorizontally(motion.defaultEffectsSpec()) + fadeOut(motion.fastEffectsSpec()),
        ) {
            IconButton(onClear, IconButtonDefaults.shapes(), Modifier.padding(start = 4.dp).size(Spacing.minTouchTarget).testTag("btn_clear_tags")) {
                Icon(painterResource(CoreRes.drawable.ic_close), stringResource(Res.string.recipes_clear_tags))
            }
        }
        LazyRow(
            modifier = Modifier.weight(1f).nestedScroll(KeepSidewaysScroll),
            contentPadding = PaddingValues(start = if (chosenIds.isEmpty()) Spacing.screenHorizontal else 4.dp, end = Spacing.screenHorizontal),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(tags, key = { it.id }) { tag ->
                val testTag = if (tag is RecipeTag.Own) "filter_tag_own_${own.indexOf(tag)}" else "filter_tag_${tag.id}"
                TagChip(tagName(tag), tag.id in chosenIds, { onChange(tag.id, it) }, Modifier.testTag(testTag), tag.icon)
            }
        }
    }
}

/** At the end of the chips, a swipe that goes on doesn't also turn to the other tab. */
private object KeepSidewaysScroll : NestedScrollConnection {
    override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource) = available.copy(y = 0f)
    override suspend fun onPostFling(consumed: Velocity, available: Velocity) = available.copy(y = 0f)
}

@PreviewLightDark
@Composable
private fun TagFilterPreview() {
    PreviewSurface { TagFilter(sampleTags, emptySet(), { _, _ -> }, {}) }
}

@PreviewLightDark
@Composable
private fun ChosenTagFilterPreview() {
    PreviewSurface { TagFilter(sampleTags, setOf("dinner"), { _, _ -> }, {}) }
}
