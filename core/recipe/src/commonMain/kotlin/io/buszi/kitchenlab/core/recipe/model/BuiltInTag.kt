package io.buszi.kitchenlab.core.recipe.model

/**
 * The tags every user has. Gemini writes their keys when it writes a recipe.
 *
 * @property key saved with recipes and used by the Gemini skill, so never change or remove one. New ones can be added.
 */
enum class BuiltInTag(val key: String, val group: TagGroup) {
    BREAKFAST("breakfast", TagGroup.MEAL),
    LUNCH("lunch", TagGroup.MEAL),
    DINNER("dinner", TagGroup.MEAL),
    DESSERT("dessert", TagGroup.MEAL),
    SNACK("snack", TagGroup.MEAL),
    DRINK("drink", TagGroup.MEAL),

    SOUP("soup", TagGroup.DISH),
    STEW("stew", TagGroup.DISH),
    SALAD("salad", TagGroup.DISH),
    SIDE("side", TagGroup.DISH),
    CASSEROLE("casserole", TagGroup.DISH),
    /** Pizza and savoury bakes. */
    SAVOURY_BAKE("savoury_bake", TagGroup.DISH),
    BREAD("bread", TagGroup.DISH),
    /** Also cookies. */
    CAKE("cake", TagGroup.DISH),
    /** Also pancakes. */
    DUMPLINGS("dumplings", TagGroup.DISH),
    SANDWICH("sandwich", TagGroup.DISH),
    /** Also dips. */
    SAUCE("sauce", TagGroup.DISH),
    PRESERVES("preserves", TagGroup.DISH),

    PASTA("pasta", TagGroup.BASE),
    RICE_AND_GROATS("rice_and_groats", TagGroup.BASE),
    POTATOES("potatoes", TagGroup.BASE),
    BEEF("beef", TagGroup.BASE),
    PORK("pork", TagGroup.BASE),
    CHICKEN("chicken", TagGroup.BASE),
    OTHER_POULTRY("other_poultry", TagGroup.BASE),
    SAUSAGE("sausage", TagGroup.BASE),
    FISH_AND_SEAFOOD("fish_and_seafood", TagGroup.BASE),
    VEGETABLES("vegetables", TagGroup.BASE),
    MUSHROOMS("mushrooms", TagGroup.BASE),
    LEGUMES("legumes", TagGroup.BASE),
    EGGS("eggs", TagGroup.BASE),
    CHEESE_AND_DAIRY("cheese_and_dairy", TagGroup.BASE),
    FRUIT("fruit", TagGroup.BASE),

    POLISH("polish", TagGroup.CUISINE),
    ITALIAN("italian", TagGroup.CUISINE),
    FRENCH("french", TagGroup.CUISINE),
    MEDITERRANEAN("mediterranean", TagGroup.CUISINE),
    MIDDLE_EASTERN("middle_eastern", TagGroup.CUISINE),
    INDIAN("indian", TagGroup.CUISINE),
    EAST_ASIAN("east_asian", TagGroup.CUISINE),
    MEXICAN("mexican", TagGroup.CUISINE),
    AMERICAN("american", TagGroup.CUISINE),

    VEGETARIAN("vegetarian", TagGroup.GOOD_TO_KNOW),
    VEGAN("vegan", TagGroup.GOOD_TO_KNOW),
    SPICY("spicy", TagGroup.GOOD_TO_KNOW),
    /** Up to 30 minutes. */
    QUICK("quick", TagGroup.GOOD_TO_KNOW),
    SLOW_COOKED("slow_cooked", TagGroup.GOOD_TO_KNOW),
    ONE_POT("one_pot", TagGroup.GOOD_TO_KNOW),
    GRILL("grill", TagGroup.GOOD_TO_KNOW),
    GOOD_FOR_FREEZING("good_for_freezing", TagGroup.GOOD_TO_KNOW),
    FOR_GUESTS("for_guests", TagGroup.GOOD_TO_KNOW),
    FESTIVE("festive", TagGroup.GOOD_TO_KNOW),
    ;

    companion object {
        /** Null if there is none, for example because a newer version of the app added it. */
        fun fromKey(key: String): BuiltInTag? = entries.find { it.key == key }
    }
}
