package io.buszi.kitchenlab.feature.recipes.tags

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.buszi.kitchenlab.core.ai.tagging.TagCheck
import io.buszi.kitchenlab.core.ai.tagging.TagLikelihood
import io.buszi.kitchenlab.core.ai.usecase.CheckRecipesForTagUseCase
import io.buszi.kitchenlab.core.database.repository.RecipeRepository
import io.buszi.kitchenlab.core.database.repository.RecipeTag
import io.buszi.kitchenlab.core.database.repository.TagRepository
import io.buszi.kitchenlab.core.model.text.withoutCaseAndDiacritics
import io.buszi.kitchenlab.core.recipe.model.BuiltInTag
import io.buszi.kitchenlab.feature.recipes.TagRoute
import io.buszi.kitchenlab.feature.recipes.look.look
import io.buszi.kitchenlab.feature.recipes.tags.model.TagDraft
import io.buszi.kitchenlab.feature.recipes.tags.model.TagFit
import io.buszi.kitchenlab.feature.recipes.tags.model.TagRecipeUi
import io.buszi.kitchenlab.feature.recipes.tags.model.TagUiState
import io.buszi.respawn.respawnMutableStateFlow
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.first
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
    private val checkRecipes: CheckRecipesForTagUseCase,
) : ViewModel() {

    private val mutableDraft = savedStateHandle.respawnMutableStateFlow(init = { TagDraft(isChecking = route.isNew) })
    private val mutableCheck = MutableStateFlow(TagCheck(recipeCount = 0, isPreparing = true))
    private var builtInNames = emptyMap<BuiltInTag, String>()
    private var checking: Job? = null

    private val saved = Channel<Unit>(Channel.BUFFERED)

    /** Emits once the chosen recipes are saved. */
    val saves: Flow<Unit> = saved.receiveAsFlow()

    val uiState: StateFlow<TagUiState> = combine(
        tagRepository.observeTags(),
        recipeRepository.observeRecipes(),
        mutableDraft,
        mutableCheck,
    ) { tags, recipes, draft, check ->
        val tag = tags.find { it.id == route.tagId } ?: return@combine TagUiState.Missing
        val savedIds = recipes.filter { recipe -> recipe.tags.any { it.id == tag.id } }.map { it.id }.toSet()
        // Recipes deleted in the meantime don't count.
        val chosenIds = draft.recipeIds?.intersect(recipes.map { it.id }.toSet()) ?: savedIds
        TagUiState.Ready(
            tag = tag,
            recipes = recipes
                .map { TagRecipeUi(it.id, it.title, it.id in chosenIds, draft.likelihoods?.let { found -> fit(found[it.id], it.id in savedIds) }, it.tags.look()) }
                .sortedWith(compareBy({ it.fit }, { -(draft.likelihoods?.get(it.id) ?: 0f) }, { it.title.withoutCaseAndDiacritics() })),
            allTags = tags,
            hasChanges = chosenIds != savedIds,
            check = check.takeIf { draft.isChecking },
            method = draft.method.takeIf { draft.likelihoods != null },
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TagUiState.Loading)

    /**
     * Starts the check of a new tag, or one that was running when the app's process ended.
     *
     * @param tagNames of the built-in tags, as the user sees them.
     */
    fun load(tagNames: Map<BuiltInTag, String>) {
        builtInNames = tagNames
        if (mutableDraft.value.isChecking) check()
    }

    fun onEvent(event: TagEvent) {
        val state = uiState.value as? TagUiState.Ready ?: return
        when (event) {
            is TagEvent.ChooseRecipe -> mutableDraft.update { draft ->
                val chosenIds = draft.recipeIds ?: state.chosenIds
                draft.copy(recipeIds = if (event.isChosen) chosenIds + event.recipeId else chosenIds - event.recipeId)
            }
            TagEvent.Save -> viewModelScope.launch {
                tagRepository.setRecipes(route.tagId, state.chosenIds)
                saved.send(Unit)
            }
            is TagEvent.Rename -> viewModelScope.launch { tagRepository.renameTag(route.tagId, event.name, event.builtInNames) }
            TagEvent.Check -> check()
            TagEvent.CancelCheck -> {
                checking?.cancel()
                mutableDraft.update { it.copy(isChecking = false) }
            }
            TagEvent.Delete -> viewModelScope.launch { tagRepository.deleteTag(route.tagId) }
        }
    }

    private fun check() {
        if (checking?.isActive == true) return
        mutableDraft.update { it.copy(isChecking = true) }
        mutableCheck.value = TagCheck(recipeCount = 0, isPreparing = true)
        checking = viewModelScope.launch {
            val name = when (val tag = uiState.filterIsInstance<TagUiState.Ready>().first().tag) {
                is RecipeTag.BuiltIn -> builtInNames.getValue(tag.tag)
                is RecipeTag.Own -> tag.name
            }
            checkRecipes(name).collect { mutableCheck.value = it }
            val result = mutableCheck.value
            val chosenIds = uiState.filterIsInstance<TagUiState.Ready>().first().chosenIds
            mutableDraft.update { draft ->
                // Without recipes, there is nothing to tell the user.
                if (result.recipeCount == 0) return@update draft.copy(isChecking = false)
                val fittingIds = result.likelihoods.filterValues { it >= TagLikelihood.FITS }.keys
                draft.copy(
                    recipeIds = (draft.recipeIds ?: chosenIds) + fittingIds,
                    isChecking = false,
                    likelihoods = result.likelihoods,
                    method = result.method,
                )
            }
        }
    }

    private fun fit(likelihood: Float?, hasTag: Boolean) = when {
        hasTag -> TagFit.HAS_TAG
        likelihood == null || likelihood < TagLikelihood.MAYBE -> TagFit.OTHER
        likelihood < TagLikelihood.FITS -> TagFit.MAYBE
        else -> TagFit.FITS
    }

    private val TagUiState.Ready.chosenIds get() = recipes.filter { it.isChosen }.map { it.id }.toSet()
}
