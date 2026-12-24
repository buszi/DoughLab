package io.buszi.kitchenlab.feature.recipes.editor

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.buszi.kitchenlab.core.ai.usecase.SuggestTagsUseCase
import io.buszi.kitchenlab.core.database.repository.RecipeRepository
import io.buszi.kitchenlab.core.database.repository.RecipeTag
import io.buszi.kitchenlab.core.database.repository.TagRepository
import io.buszi.kitchenlab.core.recipe.imported.ImportedRecipe
import io.buszi.kitchenlab.core.recipe.imported.RecipeTextReader
import io.buszi.kitchenlab.core.recipe.model.BuiltInTag
import io.buszi.kitchenlab.core.recipe.model.Recipe
import io.buszi.kitchenlab.core.ui.format.NumberFormat
import io.buszi.kitchenlab.feature.recipes.RecipeEditorRoute
import io.buszi.kitchenlab.feature.recipes.SharedRecipeInbox
import io.buszi.kitchenlab.feature.recipes.editor.model.DraftEntry
import io.buszi.kitchenlab.feature.recipes.editor.model.DraftProblems
import io.buszi.kitchenlab.feature.recipes.editor.model.PastedTags
import io.buszi.kitchenlab.feature.recipes.editor.model.RecipeDraft
import io.buszi.kitchenlab.feature.recipes.editor.model.RecipeEditorEffect
import io.buszi.kitchenlab.feature.recipes.editor.model.RecipeEditorUiState
import io.buszi.kitchenlab.feature.recipes.editor.model.RemovedEntry
import io.buszi.respawn.respawnMutableStateFlow
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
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
    private val tagRepository: TagRepository,
    private val sharedRecipes: SharedRecipeInbox,
    private val suggestTags: SuggestTagsUseCase,
) : ViewModel() {

    private val mutableDraft = savedStateHandle.respawnMutableStateFlow(init = { RecipeDraft() })

    private val ownTags: StateFlow<List<RecipeTag.Own>> = tagRepository.observeTags()
        .map { tags -> tags.filterIsInstance<RecipeTag.Own>() }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    private val builtInNames = MutableStateFlow(emptyMap<BuiltInTag, String>())

    private val effectChannel = Channel<RecipeEditorEffect>(Channel.BUFFERED)
    val effects: Flow<RecipeEditorEffect> = effectChannel.receiveAsFlow()

    private var loading: Job? = null
    private var saving: Job? = null
    private var checkingTags: Job? = null
    private var removed: RemovedEntry? = null
    private var beforePaste: RecipeDraft? = null

    val uiState: StateFlow<RecipeEditorUiState> = combine(mutableDraft, ownTags, builtInNames, ::createState)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), createState(mutableDraft.value, emptyList(), emptyMap()))

    /**
     * Reads the recipe, unless that was done before the app's process ended.
     *
     * @param format for the numbers in text fields.
     * @param tagNames of the built-in tags, as the user sees them.
     */
    fun load(format: NumberFormat, tagNames: Map<BuiltInTag, String>) {
        builtInNames.value = tagNames
        if (mutableDraft.value.isCheckingTags && checkingTags == null) checkTags()
        if (mutableDraft.value.isLoaded || loading != null) return
        loading = viewModelScope.launch {
            if (route.recipeId == null) {
                mutableDraft.update { it.copy(isLoaded = true, isWaitingForPaste = route.isFromClipboard) }
                return@launch
            }
            val saved = recipeRepository.observeRecipe(route.recipeId).first()
            val recipe = saved?.recipe
            if (recipe == null) {
                effectChannel.send(RecipeEditorEffect.Close)
            } else {
                mutableDraft.value = recipe.toDraft(format, saved.tags).copy(isWaitingForPaste = route.isFromClipboard)
                if (!route.isFromClipboard) checkTags()
            }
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
            is RecipeEditorEvent.ChangeDescription -> edit { it.copy(description = event.description) }
            is RecipeEditorEvent.ChangeTag -> edit { it.withTag(event.tagId, event.isChosen) }
            is RecipeEditorEvent.ChangeNewTag -> changeNewTag(event)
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
                checkingTags?.cancel()
                beforePaste?.let { mutableDraft.value = it }
                beforePaste = null
            }
            RecipeEditorEvent.ShowUnclear -> showUnclear()
            RecipeEditorEvent.Save -> save()
        }
    }

    private fun createState(draft: RecipeDraft, ownTags: List<RecipeTag.Own>, builtInNames: Map<BuiltInTag, String>): RecipeEditorUiState {
        val preview = draft.readPasted()
        val previewTags = preview?.tagsFor(draft, ownTags, builtInNames) ?: PastedTags()
        val isChangedByGemini = route.recipeId != null && draft.isWaitingForPaste
        return RecipeEditorUiState(
            isNew = route.recipeId == null,
            draft = draft,
            problems = if (draft.showsProblems) draft.problems() else DraftProblems(),
            preview = preview,
            previewTags = previewTags,
            changePrompt = if (isChangedByGemini) draft.changePrompt() else null,
            revision = if (isChangedByGemini) preview?.revisionOf(draft, previewTags) else null,
            ownTags = ownTags,
        )
    }

    private fun RecipeDraft.readPasted(): ImportedRecipe? {
        val recipe = pastedText?.let(RecipeTextReader::read)
        return if (route.recipeId == null) recipe else recipe?.asRevisionOf(this)
    }

    /** The tags a pasted recipe would have. */
    private fun ImportedRecipe.tagsFor(draft: RecipeDraft, ownTags: List<RecipeTag.Own>, builtInNames: Map<BuiltInTag, String>): PastedTags {
        val written = matchTags(ownTags, builtInNames)
        return if (route.recipeId == null) written else written.withKept(keptTagIds(draft), ownTags)
    }

    private fun edit(change: (RecipeDraft) -> RecipeDraft) {
        mutableDraft.update { draft ->
            val changed = change(draft)
            if (changed == draft) draft else changed.copy(hasChanges = true)
        }
    }

    private fun changeNewTag(event: RecipeEditorEvent.ChangeNewTag) {
        val change = { draft: RecipeDraft -> draft.withNewTag(event.name, event.isChosen) }
        // In a preview, nothing the user has typed changes.
        if (mutableDraft.value.pastedText != null) mutableDraft.update(change) else edit(change)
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
        val recipe = mutableDraft.value.readPasted() ?: return
        val tags = recipe.tagsFor(before, ownTags.value, builtInNames.value)
        mutableDraft.value = recipe.toDraft(format, tags.copy(unknown = tags.unknown - mutableDraft.value.leftOutTags))
        checkTags()
        if (!before.hasChanges) return
        beforePaste = before
        effectChannel.trySend(RecipeEditorEffect.OfferUndoPaste)
    }

    /** Suggests tags that the recipe doesn't have yet. Not every recipe comes with tags, and Gemini doesn't know the user's own. */
    private fun checkTags() {
        checkingTags?.cancel()
        mutableDraft.update { it.copy(isCheckingTags = true, suggestedTagIds = emptySet(), tagCheckMethod = null) }
        checkingTags = viewModelScope.launch {
            val draft = mutableDraft.value
            val own = tagRepository.observeTags().first().filterIsInstance<RecipeTag.Own>().associate { it.name to it.id }
            val builtIn = builtInNames.value.entries.sortedBy { it.key }.associate { (tag, name) -> name to tag.key }
            val ids = (builtIn + own).filterValues { it !in draft.tagIds }
            suggestTags(draft.toUnfinishedRecipe(), own.keys.filter { it in ids }, builtIn.keys.filter { it in ids }).collect { found ->
                mutableDraft.update { it.copy(suggestedTagIds = found.tagNames.map(ids::getValue).toSet(), tagCheckMethod = found.method) }
            }
            mutableDraft.update { it.copy(isCheckingTags = false) }
        }
    }

    private fun RecipeDraft.withoutPreview() = copy(pastedText = null, hasPasteFailed = false, leftOutTags = emptySet())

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
            val newTagIds = draft.chosenNewTags.map { tagRepository.addTag(it, builtInNames.value).id }
            save(draft.toRecipe(), draft.tagIds + newTagIds)
            effectChannel.send(RecipeEditorEffect.Close)
        }
    }

    private suspend fun save(recipe: Recipe, tagIds: Set<String>) {
        if (route.recipeId == null) {
            recipeRepository.createRecipe(recipe, tagIds)
            return
        }
        try {
            recipeRepository.updateRecipe(route.recipeId, recipe, tagIds)
        } catch (_: NoSuchElementException) {
            // Deleted in the meantime, but the user wants to keep what they typed.
            recipeRepository.createRecipe(recipe, tagIds)
        }
    }
}
