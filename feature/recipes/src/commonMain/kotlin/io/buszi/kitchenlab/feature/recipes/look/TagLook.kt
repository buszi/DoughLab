package io.buszi.kitchenlab.feature.recipes.look

import io.buszi.kitchenlab.core.recipe.model.BuiltInTag
import io.buszi.kitchenlab.core.ui.resources.ic_cheese
import io.buszi.kitchenlab.core.ui.resources.ic_herb
import io.buszi.kitchenlab.core.ui.resources.ic_mushroom
import io.buszi.kitchenlab.core.ui.resources.ic_salami
import io.buszi.kitchenlab.core.ui.resources.ic_vegetable
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.ic_bread
import io.buszi.kitchenlab.feature.recipes.resources.ic_cake
import io.buszi.kitchenlab.feature.recipes.resources.ic_drink
import io.buszi.kitchenlab.feature.recipes.resources.ic_egg
import io.buszi.kitchenlab.feature.recipes.resources.ic_fish
import io.buszi.kitchenlab.feature.recipes.resources.ic_grill
import io.buszi.kitchenlab.feature.recipes.resources.ic_noodles
import io.buszi.kitchenlab.feature.recipes.resources.ic_oven
import io.buszi.kitchenlab.feature.recipes.resources.ic_pasta
import io.buszi.kitchenlab.feature.recipes.resources.ic_pizza
import io.buszi.kitchenlab.feature.recipes.resources.ic_pot
import io.buszi.kitchenlab.feature.recipes.resources.ic_preserves
import io.buszi.kitchenlab.feature.recipes.resources.ic_rice
import io.buszi.kitchenlab.feature.recipes.resources.ic_sandwich
import io.buszi.kitchenlab.feature.recipes.resources.ic_sauce
import io.buszi.kitchenlab.feature.recipes.resources.ic_skillet
import io.buszi.kitchenlab.feature.recipes.resources.ic_soup
import io.buszi.kitchenlab.feature.recipes.resources.ic_spicy
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

/**
 * Null for tags that say little about what is on the plate, such as dinner or a cuisine, so that the next one decides.
 */
internal val BuiltInTag.look: RecipeLook?
    get() = when (this) {
        BuiltInTag.DRINK -> RecipeLook(Res.drawable.ic_drink, RecipeTone.WHEAT)
        BuiltInTag.SOUP -> RecipeLook(Res.drawable.ic_soup)
        BuiltInTag.STEW, BuiltInTag.SLOW_COOKED -> RecipeLook(Res.drawable.ic_pot)
        BuiltInTag.SALAD, BuiltInTag.VEGETARIAN, BuiltInTag.VEGAN -> RecipeLook(CoreRes.drawable.ic_herb, RecipeTone.GREEN)
        BuiltInTag.CASSEROLE -> RecipeLook(Res.drawable.ic_oven)
        BuiltInTag.SAVOURY_BAKE -> RecipeLook(Res.drawable.ic_pizza)
        BuiltInTag.BREAD -> RecipeLook(Res.drawable.ic_bread, RecipeTone.WHEAT)
        // Most desserts are cakes, and the tag of a cake comes after that of a dessert.
        BuiltInTag.DESSERT, BuiltInTag.CAKE -> RecipeLook(Res.drawable.ic_cake, RecipeTone.WHEAT)
        BuiltInTag.SANDWICH -> RecipeLook(Res.drawable.ic_sandwich)
        BuiltInTag.SAUCE -> RecipeLook(Res.drawable.ic_sauce)
        BuiltInTag.PRESERVES -> RecipeLook(Res.drawable.ic_preserves, RecipeTone.GREEN)
        BuiltInTag.PASTA -> RecipeLook(Res.drawable.ic_pasta, RecipeTone.WHEAT)
        BuiltInTag.RICE_AND_GROATS -> RecipeLook(Res.drawable.ic_rice, RecipeTone.WHEAT)
        BuiltInTag.SAUSAGE -> RecipeLook(CoreRes.drawable.ic_salami)
        BuiltInTag.FISH_AND_SEAFOOD -> RecipeLook(Res.drawable.ic_fish)
        BuiltInTag.VEGETABLES -> RecipeLook(CoreRes.drawable.ic_vegetable, RecipeTone.GREEN)
        BuiltInTag.MUSHROOMS -> RecipeLook(CoreRes.drawable.ic_mushroom)
        BuiltInTag.EGGS -> RecipeLook(Res.drawable.ic_egg, RecipeTone.WHEAT)
        BuiltInTag.CHEESE_AND_DAIRY -> RecipeLook(CoreRes.drawable.ic_cheese, RecipeTone.WHEAT)
        BuiltInTag.FRUIT -> RecipeLook(CoreRes.drawable.ic_vegetable, RecipeTone.WHEAT)
        BuiltInTag.EAST_ASIAN -> RecipeLook(Res.drawable.ic_noodles)
        BuiltInTag.SPICY -> RecipeLook(Res.drawable.ic_spicy)
        BuiltInTag.ONE_POT -> RecipeLook(Res.drawable.ic_skillet)
        BuiltInTag.GRILL -> RecipeLook(Res.drawable.ic_grill)
        else -> null
    }
