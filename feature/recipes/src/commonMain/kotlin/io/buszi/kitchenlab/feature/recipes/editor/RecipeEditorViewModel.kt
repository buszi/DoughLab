package io.buszi.kitchenlab.feature.recipes.editor

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.buszi.kitchenlab.core.database.repository.RecipeRepository
import io.buszi.kitchenlab.core.recipe.imported.RecipeTextReader
import io.buszi.kitchenlab.core.recipe.model.Recipe
import io.buszi.kitchenlab.core.ui.format.NumberFormat
import io.buszi.kitchenlab.feature.recipes.RecipeEditorRoute
import io.buszi.kitchenlab.feature.recipes.SharedRecipeInbox
import io.buszi.kitchenlab.feature.recipes.editor.model.DraftEntry
import io.buszi.kitchenlab.feature.recipes.editor.model.DraftProblems
import io.buszi.kitchenlab.feature.recipes.editor.model.RecipeDraft
import io.buszi.kitchenlab.feature.recipes.editor.model.RecipeEditorEffect
import io.buszi.kitchenlab.feature.recipes.editor.model.RecipeEditorUiState
import io.buszi.kitchenlab.feature.recipes.editor.model.RemovedEntry
import io.buszi.respawn.respawnMutableStateFlow
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.android.annotation.KoinViewModel
import org.koin.core.annotation.InjectedParam

@KoinViewModel
internal class RecipeEditorViewModel(
    @InjectedParam private val route: RecipeEditorRoute,
    savedStateHandle: SavedStateHandle,
    private val recipeRepository: RecipeRepository,
    private val sharedRecipes: SharedRecipeInbox,
) : ViewModel() {

    private val mutableDraft = savedStateHandle.respawnMutableStateFlow(init = { RecipeDraft() })

    private val effectChannel = Channel<RecipeEditorEffect>(Channel.BUFFERED)
    val effects: Flow<RecipeEditorEffect> = effectChannel.receiveAsFlow()

    private var loading: Job? = null
    private var saving: Job? = null
    private var removed: RemovedEntry? = null
    private var beforePaste: RecipeDraft? = null

    val uiState: StateFlow<RecipeEditorUiState> = mutableDraft
        .map { createState(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), createState(mutableDraft.value))

    /**
     * Reads the recipe, unless that was done before the app's process ended.
     *
     * @param format for the numbers in text fields.
     */
    fun load(format: NumberFormat) {
        if (mutableDraft.value.isLoaded || loading != null) return
        loading = viewModelScope.launch {
            if (route.recipeId == null) {
                mutableDraft.update { it.copy(isLoaded = true, isWaitingForPaste = route.isFromClipboard) }
                return@launch
            }
            val recipe = recipeRepository.observeRecipe(route.recipeId).first()?.recipe
            if (recipe == null) effectChannel.send(RecipeEditorEffect.Close) else mutableDraft.value = recipe.toDraft(format)
        }
    }

    /**
     * Takes shared recipes as if they were pasted here, but only while the editor waits for one or shows a preview.
     * Call it only while the editor is on the screen, since others may be open below it.
     */
    suspend fun receiveShared() {
        mutableDraft.first { it.isLoaded }
        sharedRecipes.text.filterNotNull().collect { text ->
            if (mutableDraft.value.isWaitingForPaste) {
                sharedRecipes.clear()
                paste(text)
            } else {
                effectChannel.send(RecipeEditorEffect.OpenShared)
            }
        }
    }

    fun onEvent(event: RecipeEditorEvent) {
        when (event) {
            is RecipeEditorEvent.ChangeTitle -> edit { it.copy(title = event.title) }
            is RecipeEditorEvent.ChangeServings -> edit { it.copy(servings = event.servings) }
            RecipeEditorEvent.AddIngredient -> edit { it.withIngredient(DraftEntry.Ingredient(newEntryId())) }
            RecipeEditorEvent.AddIngredientHeading -> edit { it.withIngredient(DraftEntry.Heading(newEntryId())) }
            RecipeEditorEvent.AddStep -> edit { it.withStep(DraftEntry.Step(newEntryId())) }
            RecipeEditorEvent.AddStepHeading -> edit { it.withStep(DraftEntry.Heading(newEntryId())) }
            is RecipeEditorEvent.ChangeEntry -> edit { it.withChanged(event.entry) }
            is RecipeEditorEvent.SetMain -> edit { it.copy(mainIngredientId = event.ingredientId.takeIf { event.isMain }) }
            is RecipeEditorEvent.OpenEntry -> mutableDraft.update { it.withOpen(event.id) }
            is RecipeEditorEvent.MoveEntry -> edit { it.withMoved(event.id, event.isDown) }
            is RecipeEditorEvent.MoveEntryTo -> edit { it.withMoved(event.id, event.targetId) }
            is RecipeEditorEvent.RemoveEntry -> remove(event.id)
            RecipeEditorEvent.UndoRemove -> {
                removed?.let { entry -> edit { it.withRestored(entry) } }
                removed = null
            }
            is RecipeEditorEvent.Paste -> paste(event.text.orEmpty())
            RecipeEditorEvent.ClosePreview -> mutableDraft.update { it.withoutPreview() }
            is RecipeEditorEvent.ContinueInEditor -> continueInEditor(event.format)
            RecipeEditorEvent.UndoPaste -> {
                beforePaste?.let { mutableDraft.value = it }
                beforePaste = null
            }
            RecipeEditorEvent.ShowUnclear -> showUnclear()
            RecipeEditorEvent.Save -> save()
        }
    }

    private fun createState(draft: RecipeDraft) = RecipeEditorUiState(
        isNew = route.recipeId == null,
        draft = draft,
        problems = if (draft.showsProblems) draft.problems() else DraftProblems(),
        preview = draft.pastedText?.let(RecipeTextReader::read),
    )

    private fun edit(change: (RecipeDraft) -> RecipeDraft) {
        mutableDraft.update { draft ->
            val changed = change(draft)
            if (changed == draft) draft else changed.copy(hasChanges = true)
        }
    }

    private fun remove(id: String) {
        val entry = mutableDraft.value.find(id) ?: return
        edit { it.without(id) }
        if (entry.entry.isBlank) return
        removed = entry
        effectChannel.trySend(RecipeEditorEffect.OfferUndo)
    }

    private fun paste(text: String) {
        mutableDraft.update { draft ->
            when {
                !draft.isWaitingForPaste -> draft
                // A preview stays, since the user may have copied its problems and not yet the corrected recipe.
                RecipeTextReader.read(text) == null -> draft.copy(hasPasteFailed = true)
                else -> draft.copy(pastedText = text, hasPasteFailed = false)
            }
        }
    }

    private fun continueInEditor(format: NumberFormat) {
        val before = mutableDraft.value.withoutPreview()
        // A second tap can come before the preview is gone.
        val recipe = mutableDraft.value.pastedText?.let(RecipeTextReader::read) ?: return
        mutableDraft.value = recipe.toDraft(format)
        if (!before.hasChanges) return
        beforePaste = before
        effectChannel.trySend(RecipeEditorEffect.OfferUndoPaste)
    }

    private fun RecipeDraft.withoutPreview() = copy(pastedText = null, hasPasteFailed = false)

    private fun showUnclear() {
        val id = mutableDraft.value.nextUnclearId() ?: return
        mutableDraft.update { it.withOpen(id) }
        effectChannel.trySend(RecipeEditorEffect.ShowProblem(id))
    }

    private fun save() {
        if (saving?.isActive == true) return
        val draft = mutableDraft.value
        val problems = draft.problems()
        if (!problems.isEmpty) {
            val entryId = if (problems.hasNoTitle || problems.hasWrongServings) null else problems.entries.keys.first()
            mutableDraft.update { it.copy(showsProblems = true).withOpen(entryId) }
            effectChannel.trySend(RecipeEditorEffect.ShowProblem(entryId))
            return
        }
        saving = viewModelScope.launch {
            save(draft.toRecipe())
            effectChannel.send(RecipeEditorEffect.Close)
        }
    }

    private suspend fun save(recipe: Recipe) {
        if (route.recipeId == null) {
            recipeRepository.createRecipe(recipe)
            return
        }
        try {
            recipeRepository.updateRecipe(route.recipeId, recipe)
        } catch (_: NoSuchElementException) {
            // Deleted in the meantime, but the user wants to keep what they typed.
            recipeRepository.createRecipe(recipe)
        }
    }
}
