package io.buszi.kitchenlab.feature.recipes.tags

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.buszi.kitchenlab.core.database.repository.RecipeRepository
import io.buszi.kitchenlab.core.database.repository.TagRepository
import io.buszi.kitchenlab.core.recipe.model.BuiltInTag
import io.buszi.kitchenlab.feature.recipes.tags.model.TagListUiState
import io.buszi.kitchenlab.feature.recipes.tags.model.TagUsage
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.koin.android.annotation.KoinViewModel

@KoinViewModel
internal class TagListViewModel(private val tagRepository: TagRepository, recipeRepository: RecipeRepository) : ViewModel() {

    private val added = Channel<String>(Channel.BUFFERED)

    /** Ids of new tags to open. */
    val addedIds: Flow<String> = added.receiveAsFlow()

    val uiState: StateFlow<TagListUiState> = combine(tagRepository.observeTags(), recipeRepository.observeRecipes()) { tags, recipes ->
        val counts = recipes.flatMap { it.tags }.groupingBy { it.id }.eachCount()
        TagListUiState(isLoading = false, tags = tags.map { TagUsage(it, counts[it.id] ?: 0) })
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TagListUiState())

    fun add(name: String, builtInNames: Map<BuiltInTag, String>) {
        viewModelScope.launch { added.send(tagRepository.addTag(name, builtInNames).id) }
    }
}
