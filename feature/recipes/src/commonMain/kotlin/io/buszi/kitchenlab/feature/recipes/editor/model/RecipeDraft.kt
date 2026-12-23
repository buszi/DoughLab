package io.buszi.kitchenlab.feature.recipes.editor.model

import io.buszi.kitchenlab.core.ai.tagging.TagCheckMethod
import kotlinx.serialization.Serializable

/**
 * An unfinished recipe. Everything here survives the end of the app's process.
 *
 * @property isLoaded false until the saved recipe has been read.
 * @property hasChanges whether leaving would lose something.
 * @property showsProblems whether the user has tried to save, so mistakes should be pointed out.
 * @property mainIngredientId counts only while that ingredient [can be the main one][DraftEntry.Ingredient.canBeMain].
 * @property openEntryId the only card that can be edited now, or [TAGS_ID]. The others are shown in short.
 * @property isWaitingForPaste whether the user is going to paste the recipe, which they may still have to copy.
 * @property pastedText a text with a recipe that the user is looking at before it takes the place of this draft.
 * @property hasPasteFailed whether there was no recipe in what they last pasted.
 * @property unclearIds pasted entries that weren't fully understood, until the user has opened and closed them.
 * @property newTags names of pasted tags that will be added to the user's own when the recipe is saved.
 * @property leftOutTags those of [newTags], or of the tags in [pastedText], that the user doesn't want.
 * @property isCheckingTags whether it is being found out which tags fit this pasted or saved recipe. Starts again if the app's process ends.
 * @property suggestedTagIds what was found out so far, in that order. The user still has to choose them.
 * @property tagCheckMethod how it was found out, or null if there was nothing to check.
 */
@Serializable
internal data class RecipeDraft(
    val isLoaded: Boolean = false,
    val hasChanges: Boolean = false,
    val showsProblems: Boolean = false,
    val title: String = "",
    val servings: String = "",
    val ingredients: List<DraftEntry> = emptyList(),
    val steps: List<DraftEntry> = emptyList(),
    val mainIngredientId: String? = null,
    val openEntryId: String? = null,
    val isWaitingForPaste: Boolean = false,
    val pastedText: String? = null,
    val hasPasteFailed: Boolean = false,
    val unclearIds: Set<String> = emptySet(),
    val description: String = "",
    val tagIds: Set<String> = emptySet(),
    val newTags: List<String> = emptyList(),
    val leftOutTags: Set<String> = emptySet(),
    val isCheckingTags: Boolean = false,
    val suggestedTagIds: Set<String> = emptySet(),
    val tagCheckMethod: TagCheckMethod? = null,
) {
    val servingsNumber: Int? get() = servings.trim().toIntOrNull()?.takeIf { it > 0 }

    val chosenNewTags: List<String> get() = newTags - leftOutTags

    /** Unlike [mainIngredientId], null if that ingredient can't be the main one. */
    val validMainIngredientId: String?
        get() = mainIngredientId?.takeIf { id -> ingredients.any { it.id == id && it is DraftEntry.Ingredient && it.canBeMain } }

    fun problems() = DraftProblems(
        hasNoTitle = title.isBlank(),
        hasWrongServings = servingsNumber == null,
        entries = (ingredients + steps).associate { it.id to it.problems() }.filterValues { it.isNotEmpty() },
    )

    fun withTag(id: String, isChosen: Boolean) = copy(tagIds = if (isChosen) tagIds + id else tagIds - id)

    fun withNewTag(name: String, isChosen: Boolean) = copy(leftOutTags = if (isChosen) leftOutTags - name else leftOutTags + name)

    /** A new card isn't a mistake while it is being filled in, so problems are hidden until the next attempt to save. */
    fun withIngredient(entry: DraftEntry) = copy(ingredients = ingredients + entry, showsProblems = false).withOpen(entry.id)

    fun withStep(entry: DraftEntry) = copy(steps = steps + entry, showsProblems = false).withOpen(entry.id)

    /** Closes the card that was open, which also counts as having checked it. */
    fun withOpen(id: String?) = if (id == openEntryId) this else copy(openEntryId = id, unclearIds = unclearIds - setOfNotNull(openEntryId))

    /** The first entry to check, in the order they are shown. The open one only if it is the last. */
    fun nextUnclearId(): String? {
        val unclear = (ingredients + steps).map { it.id }.filter { it in unclearIds }
        return unclear.firstOrNull { it != openEntryId } ?: unclear.firstOrNull()
    }

    fun withChanged(entry: DraftEntry) = editLists { entries -> entries.map { if (it.id == entry.id) entry else it } }

    /** Moves an entry to the place of another one in the same list. */
    fun withMoved(id: String, targetId: String) = editLists { entries ->
        val from = entries.indexOfFirst { it.id == id }
        val to = entries.indexOfFirst { it.id == targetId }
        if (from < 0 || to < 0) entries else entries.toMutableList().apply { add(to, removeAt(from)) }
    }

    /** Moves an entry one place up or down, if it isn't at the end already. */
    fun withMoved(id: String, isDown: Boolean): RecipeDraft {
        val entries = if (ingredients.any { it.id == id }) ingredients else steps
        val neighbor = entries.getOrNull(entries.indexOfFirst { it.id == id } + if (isDown) 1 else -1) ?: return this
        return withMoved(id, neighbor.id)
    }

    fun find(id: String): RemovedEntry? {
        val isInIngredients = ingredients.any { it.id == id }
        val entries = if (isInIngredients) ingredients else steps
        val index = entries.indexOfFirst { it.id == id }
        return entries.getOrNull(index)?.let { RemovedEntry(it, index, isInIngredients) }
    }

    fun without(id: String) = editLists { entries -> entries.filterNot { it.id == id } }.copy(unclearIds = unclearIds - id)

    fun withRestored(removed: RemovedEntry): RecipeDraft {
        fun List<DraftEntry>.restored() = toMutableList().apply { add(removed.index.coerceAtMost(size), removed.entry) }
        return if (removed.isInIngredients) copy(ingredients = ingredients.restored()) else copy(steps = steps.restored())
    }

    private fun editLists(edit: (List<DraftEntry>) -> List<DraftEntry>) = copy(ingredients = edit(ingredients), steps = edit(steps))

    private fun DraftEntry.problems(): Set<EntryProblem> = when {
        isBlank -> emptySet()
        this is DraftEntry.Ingredient -> setOfNotNull(
            EntryProblem.NO_NAME.takeIf { name.isBlank() },
            EntryProblem.WRONG_AMOUNT.takeIf { !isTextOnly && amount == null },
        )
        this is DraftEntry.Step -> setOfNotNull(EntryProblem.NO_TEXT.takeIf { text.written.isBlank() })
        else -> emptySet()
    }

    companion object {
        /** Works as an [openEntryId], because the tags are a card like the others. */
        const val TAGS_ID = "tags"
    }
}
