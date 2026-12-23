package io.buszi.kitchenlab.feature.recipes

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.koin.core.annotation.Single

/**
 * Holds a text shared from another app until a recipe editor takes it. It is only on its way here, since the editor
 * keeps it in its own saved state.
 */
@Single
class SharedRecipeInbox {
    private val mutableText = MutableStateFlow<String?>(null)
    val text: StateFlow<String?> = mutableText.asStateFlow()

    fun put(text: String) {
        mutableText.value = text
    }

    fun clear() {
        mutableText.value = null
    }
}
