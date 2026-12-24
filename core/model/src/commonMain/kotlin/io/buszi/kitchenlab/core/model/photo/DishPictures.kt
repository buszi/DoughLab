package io.buszi.kitchenlab.core.model.photo

/**
 * The paths of the photos that stand for something on lists and headers. What has no photo isn't in the maps.
 *
 * @property ofItems the main photos, by the id of the bake or planned recipe.
 * @property ofSources the pictures of plans or recipes, by their id.
 */
data class DishPictures(val ofItems: Map<String, String> = emptyMap(), val ofSources: Map<String, String> = emptyMap())
