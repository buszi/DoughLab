package io.buszi.kitchenlab.core.ai.model

/** @property text the whole recipe, written for a language model. */
data class DescribedRecipe(val id: String, val title: String, val text: String)
