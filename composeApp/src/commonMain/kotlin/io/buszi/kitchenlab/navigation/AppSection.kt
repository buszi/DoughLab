package io.buszi.kitchenlab.navigation

import androidx.navigation3.runtime.NavKey
import io.buszi.kitchenlab.composeapp.resources.Res
import io.buszi.kitchenlab.composeapp.resources.ic_dough_section
import io.buszi.kitchenlab.composeapp.resources.ic_home
import io.buszi.kitchenlab.composeapp.resources.section_dough
import io.buszi.kitchenlab.composeapp.resources.section_home
import io.buszi.kitchenlab.composeapp.resources.section_recipes
import io.buszi.kitchenlab.core.ui.resources.ic_recipes
import io.buszi.kitchenlab.feature.dough.DoughHomeRoute
import io.buszi.kitchenlab.feature.home.HomeRoute
import io.buszi.kitchenlab.feature.recipes.RecipeListRoute
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes
import io.buszi.kitchenlab.feature.recipes.resources.Res as RecipesRes

/** @property root the first screen of the section, and the only one with the bottom bar. */
internal enum class AppSection(val root: NavKey, val title: StringResource, val icon: DrawableResource, val testTag: String) {
    HOME(HomeRoute, Res.string.section_home, Res.drawable.ic_home, "section_home"),
    DOUGH(DoughHomeRoute, Res.string.section_dough, Res.drawable.ic_dough_section, "section_dough"),
    RECIPES(RecipeListRoute, Res.string.section_recipes, CoreRes.drawable.ic_recipes, "section_recipes"),
}
