package io.buszi.kitchenlab.feature.recipes.look

import androidx.compose.runtime.Immutable
import io.buszi.kitchenlab.core.database.repository.RecipeTag
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.ic_meal
import org.jetbrains.compose.resources.DrawableResource

/** How a recipe is shown on its card and screen. By default as one without a tag that has an icon. */
@Immutable
internal data class RecipeLook(val icon: DrawableResource = Res.drawable.ic_meal, val tone: RecipeTone = RecipeTone.SAVOURY)

/** That of the first tag that has an icon. */
internal fun List<RecipeTag>.look(): RecipeLook = firstNotNullOfOrNull { (it as? RecipeTag.BuiltIn)?.tag?.look } ?: RecipeLook()

/** Null if the tag has none. */
internal val RecipeTag.icon: DrawableResource? get() = (this as? RecipeTag.BuiltIn)?.tag?.look?.icon
