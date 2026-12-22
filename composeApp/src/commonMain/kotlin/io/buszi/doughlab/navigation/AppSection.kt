package io.buszi.doughlab.navigation

import androidx.navigation3.runtime.NavKey
import io.buszi.doughlab.feature.home.HomeRoute
import io.buszi.doughlab.feature.recipes.RecipeListRoute
import io.buszi.doughlab.feature.recipes.resources.ic_recipes
import io.buszi.doughlab.composeapp.resources.Res
import io.buszi.doughlab.composeapp.resources.ic_dough_section
import io.buszi.doughlab.composeapp.resources.section_dough
import io.buszi.doughlab.composeapp.resources.section_recipes
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import io.buszi.doughlab.feature.recipes.resources.Res as RecipesRes

/** @property root the first screen of the section, and the only one with the bottom bar. */
internal enum class AppSection(val root: NavKey, val title: StringResource, val icon: DrawableResource, val testTag: String) {
    DOUGH(HomeRoute, Res.string.section_dough, Res.drawable.ic_dough_section, "section_dough"),
    RECIPES(RecipeListRoute, Res.string.section_recipes, RecipesRes.drawable.ic_recipes, "section_recipes"),
}
