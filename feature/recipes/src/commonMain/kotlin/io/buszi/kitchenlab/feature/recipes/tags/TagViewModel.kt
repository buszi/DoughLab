package io.buszi.kitchenlab.feature.recipes.tags

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.buszi.kitchenlab.core.database.repository.RecipeRepository
import io.buszi.kitchenlab.core.database.repository.TagRepository
import io.buszi.kitchenlab.core.model.text.withoutCaseAndDiacritics
import io.buszi.kitchenlab.feature.recipes.TagRoute
import io.buszi.kitchenlab.feature.recipes.tags.model.TagDraft
import io.buszi.kitchenlab.feature.recipes.tags.model.TagRecipeUi
import io.buszi.kitchenlab.feature.recipes.tags.model.TagUiState
import io.buszi.respawn.respawnMutableStateFlow
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.android.annotation.KoinViewModel
import org.koin.core.annotation.InjectedParam

@KoinViewModel
internal class TagViewModel(
    @InjectedParam private val route: TagRoute,
    savedStateHandle: SavedStateHandle,
    private val tagRepository: TagRepository,
    recipeRepository: RecipeRepository,
) : ViewModel() {

    private val mutableDraft = savedStateHandle.respawnMutableStateFlow(init = { TagDraft() })

    private val saved = Channel<Unit>(Channel.BUFFERED)

    /** Emits once the chosen recipes are saved. */
    val saves: Flow<Unit> = saved.receiveAsFlow()

    val uiState: StateFlow<TagUiState> = combine(
        tagRepository.observeTags(),
        recipeRepository.observeRecipes(),
        mutableDraft,
    ) { tags, recipes, draft ->
        val tag = tags.find { it.id == route.tagId } ?: return@combine TagUiState.Missing
        val savedIds = recipes.filter { recipe -> recipe.tags.any { it.id == tag.id } }.map { it.id }.toSet()
        // Recipes deleted in the meantime don't count.
        val chosenIds = draft.recipeIds?.intersect(recipes.map { it.id }.toSet()) ?: savedIds
        TagUiState.Ready(
            tag = tag,
            recipes = recipes.map { TagRecipeUi(it.id, it.title, it.id in chosenIds) }.sortedBy { it.title.withoutCaseAndDiacritics() },
            allTags = tags,
            hasChanges = chosenIds != savedIds,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TagUiState.Loading)

    fun onEvent(event: TagEvent) {
        val state = uiState.value as? TagUiState.Ready ?: return
        when (event) {
            is TagEvent.ChooseRecipe -> mutableDraft.update { draft ->
                val chosenIds = draft.recipeIds ?: state.chosenIds
                TagDraft(if (event.isChosen) chosenIds + event.recipeId else chosenIds - event.recipeId)
            }
            TagEvent.Save -> viewModelScope.launch {
                tagRepository.setRecipes(route.tagId, state.chosenIds)
                saved.send(Unit)
            }
            is TagEvent.Rename -> viewModelScope.launch { tagRepository.renameTag(route.tagId, event.name, event.builtInNames) }
            TagEvent.Delete -> viewModelScope.launch { tagRepository.deleteTag(route.tagId) }
        }
    }

    private val TagUiState.Ready.chosenIds get() = recipes.filter { it.isChosen }.map { it.id }.toSet()
}
