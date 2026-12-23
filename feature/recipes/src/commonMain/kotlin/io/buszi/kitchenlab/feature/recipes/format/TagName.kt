package io.buszi.kitchenlab.feature.recipes.format

import androidx.compose.runtime.Composable
import io.buszi.kitchenlab.core.database.repository.RecipeTag
import io.buszi.kitchenlab.core.recipe.model.BuiltInTag
import io.buszi.kitchenlab.core.recipe.model.TagGroup
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.tag_american
import io.buszi.kitchenlab.feature.recipes.resources.tag_beef
import io.buszi.kitchenlab.feature.recipes.resources.tag_bread
import io.buszi.kitchenlab.feature.recipes.resources.tag_breakfast
import io.buszi.kitchenlab.feature.recipes.resources.tag_cake
import io.buszi.kitchenlab.feature.recipes.resources.tag_casserole
import io.buszi.kitchenlab.feature.recipes.resources.tag_cheese_and_dairy
import io.buszi.kitchenlab.feature.recipes.resources.tag_chicken
import io.buszi.kitchenlab.feature.recipes.resources.tag_dessert
import io.buszi.kitchenlab.feature.recipes.resources.tag_dinner
import io.buszi.kitchenlab.feature.recipes.resources.tag_drink
import io.buszi.kitchenlab.feature.recipes.resources.tag_dumplings
import io.buszi.kitchenlab.feature.recipes.resources.tag_east_asian
import io.buszi.kitchenlab.feature.recipes.resources.tag_eggs
import io.buszi.kitchenlab.feature.recipes.resources.tag_festive
import io.buszi.kitchenlab.feature.recipes.resources.tag_fish_and_seafood
import io.buszi.kitchenlab.feature.recipes.resources.tag_for_guests
import io.buszi.kitchenlab.feature.recipes.resources.tag_french
import io.buszi.kitchenlab.feature.recipes.resources.tag_fruit
import io.buszi.kitchenlab.feature.recipes.resources.tag_good_for_freezing
import io.buszi.kitchenlab.feature.recipes.resources.tag_grill
import io.buszi.kitchenlab.feature.recipes.resources.tag_group_base
import io.buszi.kitchenlab.feature.recipes.resources.tag_group_cuisine
import io.buszi.kitchenlab.feature.recipes.resources.tag_group_dish
import io.buszi.kitchenlab.feature.recipes.resources.tag_group_good_to_know
import io.buszi.kitchenlab.feature.recipes.resources.tag_group_meal
import io.buszi.kitchenlab.feature.recipes.resources.tag_indian
import io.buszi.kitchenlab.feature.recipes.resources.tag_italian
import io.buszi.kitchenlab.feature.recipes.resources.tag_legumes
import io.buszi.kitchenlab.feature.recipes.resources.tag_lunch
import io.buszi.kitchenlab.feature.recipes.resources.tag_mediterranean
import io.buszi.kitchenlab.feature.recipes.resources.tag_mexican
import io.buszi.kitchenlab.feature.recipes.resources.tag_middle_eastern
import io.buszi.kitchenlab.feature.recipes.resources.tag_mushrooms
import io.buszi.kitchenlab.feature.recipes.resources.tag_one_pot
import io.buszi.kitchenlab.feature.recipes.resources.tag_other_poultry
import io.buszi.kitchenlab.feature.recipes.resources.tag_pasta
import io.buszi.kitchenlab.feature.recipes.resources.tag_polish
import io.buszi.kitchenlab.feature.recipes.resources.tag_pork
import io.buszi.kitchenlab.feature.recipes.resources.tag_potatoes
import io.buszi.kitchenlab.feature.recipes.resources.tag_preserves
import io.buszi.kitchenlab.feature.recipes.resources.tag_quick
import io.buszi.kitchenlab.feature.recipes.resources.tag_rice_and_groats
import io.buszi.kitchenlab.feature.recipes.resources.tag_salad
import io.buszi.kitchenlab.feature.recipes.resources.tag_sandwich
import io.buszi.kitchenlab.feature.recipes.resources.tag_sauce
import io.buszi.kitchenlab.feature.recipes.resources.tag_sausage
import io.buszi.kitchenlab.feature.recipes.resources.tag_savoury_bake
import io.buszi.kitchenlab.feature.recipes.resources.tag_side
import io.buszi.kitchenlab.feature.recipes.resources.tag_slow_cooked
import io.buszi.kitchenlab.feature.recipes.resources.tag_snack
import io.buszi.kitchenlab.feature.recipes.resources.tag_soup
import io.buszi.kitchenlab.feature.recipes.resources.tag_spicy
import io.buszi.kitchenlab.feature.recipes.resources.tag_stew
import io.buszi.kitchenlab.feature.recipes.resources.tag_vegan
import io.buszi.kitchenlab.feature.recipes.resources.tag_vegetables
import io.buszi.kitchenlab.feature.recipes.resources.tag_vegetarian
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun tagName(tag: RecipeTag): String = when (tag) {
    is RecipeTag.BuiltIn -> stringResource(tag.tag.nameRes)
    is RecipeTag.Own -> tag.name
}

/** What the user sees, to tell whether a name they or Gemini wrote is already taken. */
@Composable
internal fun builtInTagNames(): Map<BuiltInTag, String> = BuiltInTag.entries.associateWith { stringResource(it.nameRes) }

@Composable
internal fun tagGroupName(group: TagGroup): String = stringResource(
    when (group) {
        TagGroup.MEAL -> Res.string.tag_group_meal
        TagGroup.DISH -> Res.string.tag_group_dish
        TagGroup.BASE -> Res.string.tag_group_base
        TagGroup.CUISINE -> Res.string.tag_group_cuisine
        TagGroup.GOOD_TO_KNOW -> Res.string.tag_group_good_to_know
    },
)

private val BuiltInTag.nameRes: StringResource
    get() = when (this) {
        BuiltInTag.BREAKFAST -> Res.string.tag_breakfast
        BuiltInTag.LUNCH -> Res.string.tag_lunch
        BuiltInTag.DINNER -> Res.string.tag_dinner
        BuiltInTag.DESSERT -> Res.string.tag_dessert
        BuiltInTag.SNACK -> Res.string.tag_snack
        BuiltInTag.DRINK -> Res.string.tag_drink
        BuiltInTag.SOUP -> Res.string.tag_soup
        BuiltInTag.STEW -> Res.string.tag_stew
        BuiltInTag.SALAD -> Res.string.tag_salad
        BuiltInTag.SIDE -> Res.string.tag_side
        BuiltInTag.CASSEROLE -> Res.string.tag_casserole
        BuiltInTag.SAVOURY_BAKE -> Res.string.tag_savoury_bake
        BuiltInTag.BREAD -> Res.string.tag_bread
        BuiltInTag.CAKE -> Res.string.tag_cake
        BuiltInTag.DUMPLINGS -> Res.string.tag_dumplings
        BuiltInTag.SANDWICH -> Res.string.tag_sandwich
        BuiltInTag.SAUCE -> Res.string.tag_sauce
        BuiltInTag.PRESERVES -> Res.string.tag_preserves
        BuiltInTag.PASTA -> Res.string.tag_pasta
        BuiltInTag.RICE_AND_GROATS -> Res.string.tag_rice_and_groats
        BuiltInTag.POTATOES -> Res.string.tag_potatoes
        BuiltInTag.BEEF -> Res.string.tag_beef
        BuiltInTag.PORK -> Res.string.tag_pork
        BuiltInTag.CHICKEN -> Res.string.tag_chicken
        BuiltInTag.OTHER_POULTRY -> Res.string.tag_other_poultry
        BuiltInTag.SAUSAGE -> Res.string.tag_sausage
        BuiltInTag.FISH_AND_SEAFOOD -> Res.string.tag_fish_and_seafood
        BuiltInTag.VEGETABLES -> Res.string.tag_vegetables
        BuiltInTag.MUSHROOMS -> Res.string.tag_mushrooms
        BuiltInTag.LEGUMES -> Res.string.tag_legumes
        BuiltInTag.EGGS -> Res.string.tag_eggs
        BuiltInTag.CHEESE_AND_DAIRY -> Res.string.tag_cheese_and_dairy
        BuiltInTag.FRUIT -> Res.string.tag_fruit
        BuiltInTag.POLISH -> Res.string.tag_polish
        BuiltInTag.ITALIAN -> Res.string.tag_italian
        BuiltInTag.FRENCH -> Res.string.tag_french
        BuiltInTag.MEDITERRANEAN -> Res.string.tag_mediterranean
        BuiltInTag.MIDDLE_EASTERN -> Res.string.tag_middle_eastern
        BuiltInTag.INDIAN -> Res.string.tag_indian
        BuiltInTag.EAST_ASIAN -> Res.string.tag_east_asian
        BuiltInTag.MEXICAN -> Res.string.tag_mexican
        BuiltInTag.AMERICAN -> Res.string.tag_american
        BuiltInTag.VEGETARIAN -> Res.string.tag_vegetarian
        BuiltInTag.VEGAN -> Res.string.tag_vegan
        BuiltInTag.SPICY -> Res.string.tag_spicy
        BuiltInTag.QUICK -> Res.string.tag_quick
        BuiltInTag.SLOW_COOKED -> Res.string.tag_slow_cooked
        BuiltInTag.ONE_POT -> Res.string.tag_one_pot
        BuiltInTag.GRILL -> Res.string.tag_grill
        BuiltInTag.GOOD_FOR_FREEZING -> Res.string.tag_good_for_freezing
        BuiltInTag.FOR_GUESTS -> Res.string.tag_for_guests
        BuiltInTag.FESTIVE -> Res.string.tag_festive
    }
