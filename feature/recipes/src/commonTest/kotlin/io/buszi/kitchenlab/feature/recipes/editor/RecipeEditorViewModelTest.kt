package io.buszi.kitchenlab.feature.recipes.editor

import androidx.lifecycle.SavedStateHandle
import io.buszi.kitchenlab.core.ai.tagging.TagCheckMethod
import io.buszi.kitchenlab.core.ai.usecase.SuggestTagsUseCase
import io.buszi.kitchenlab.core.database.repository.RecipeTag
import io.buszi.kitchenlab.core.recipe.imported.ImportProblemKind
import io.buszi.kitchenlab.core.recipe.model.BuiltInTag
import io.buszi.kitchenlab.core.recipe.model.IngredientSection
import io.buszi.kitchenlab.core.recipe.model.Quantity
import io.buszi.kitchenlab.core.recipe.model.Recipe
import io.buszi.kitchenlab.core.recipe.model.RecipeIngredient
import io.buszi.kitchenlab.core.recipe.model.RecipeStep
import io.buszi.kitchenlab.core.recipe.model.RecipeUnit
import io.buszi.kitchenlab.core.recipe.model.StepSection
import io.buszi.kitchenlab.core.recipe.scaling.DisplayUnit
import io.buszi.kitchenlab.core.recipe.text.AmountRecognizer.recognize
import io.buszi.kitchenlab.core.recipe.text.withScaling
import io.buszi.kitchenlab.core.ui.format.NumberFormat
import io.buszi.kitchenlab.feature.recipes.FakeRecipeRepository
import io.buszi.kitchenlab.feature.recipes.FakeTagJudge
import io.buszi.kitchenlab.feature.recipes.FakeTagRepository
import io.buszi.kitchenlab.feature.recipes.RecipeEditorRoute
import io.buszi.kitchenlab.feature.recipes.SharedRecipeInbox
import io.buszi.kitchenlab.feature.recipes.editor.model.DraftEntry
import io.buszi.kitchenlab.feature.recipes.editor.model.DraftProblems
import io.buszi.kitchenlab.feature.recipes.editor.model.EntryProblem
import io.buszi.kitchenlab.feature.recipes.editor.model.PastedTags
import io.buszi.kitchenlab.feature.recipes.editor.model.RecipeDraft
import io.buszi.kitchenlab.feature.recipes.editor.model.RecipeEditorEffect
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class RecipeEditorViewModelTest {

    private val polish = NumberFormat(",", " ")
    private val lasagna = Recipe(
        title = "Lasagna",
        servings = 6.0,
        ingredientSections = listOf(
            IngredientSection(
                title = null,
                ingredients = listOf(
                    RecipeIngredient("pasta", "Pasta", Quantity.Amount(1250.0, unit = RecipeUnit.GRAM)),
                    RecipeIngredient("garlic", "Garlic", Quantity.Amount(4.0, 5.0, RecipeUnit.CLOVE), recognize("about 20 g, sliced")),
                ),
            ),
            IngredientSection(
                title = "Béchamel",
                ingredients = listOf(
                    RecipeIngredient("milk", "Milk", Quantity.Amount(0.5, unit = RecipeUnit.TABLESPOON)),
                    RecipeIngredient("nutmeg", "Nutmeg", Quantity.TextOnly("a pinch")),
                ),
            ),
        ),
        stepSections = listOf(StepSection("Béchamel", listOf(RecipeStep("Heat", recognize("Heat 1,5 l in a 3 l pot").withScaling(3, false))))),
        mainIngredientId = "pasta",
        description = "Baked pasta with a meat sauce.",
    )
    private val repository = FakeRecipeRepository(listOf(FakeRecipeRepository.saved("lasagna", lasagna, setOf("dinner", "Family"))))
    private val tags = FakeTagRepository("Family")
    private val tagNames = mapOf(BuiltInTag.SOUP to "Zupa", BuiltInTag.QUICK to "Szybkie (do 30 min)")
    private val inbox = SharedRecipeInbox()
    private val judge = FakeTagJudge()
    private val effects = mutableListOf<RecipeEditorEffect>()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun test(
        recipeId: String?,
        isFromClipboard: Boolean = false,
        block: suspend TestScope.(RecipeEditorViewModel) -> Unit,
    ) = runTest {
        val viewModel = RecipeEditorViewModel(RecipeEditorRoute(recipeId, isFromClipboard), SavedStateHandle(), repository, tags, inbox, SuggestTagsUseCase(judge))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.effects.collect { effects += it } }
        viewModel.load(polish, tagNames)
        block(viewModel)
    }

    private val RecipeEditorViewModel.draft get() = uiState.value.draft

    private fun RecipeEditorViewModel.addIngredient(change: DraftEntry.Ingredient.() -> DraftEntry.Ingredient) {
        onEvent(RecipeEditorEvent.AddIngredient)
        onEvent(RecipeEditorEvent.ChangeEntry((draft.ingredients.last() as DraftEntry.Ingredient).change()))
    }

    private fun RecipeEditorViewModel.addStep(title: String, text: String) {
        onEvent(RecipeEditorEvent.AddStep)
        onEvent(RecipeEditorEvent.ChangeEntry((draft.steps.last() as DraftEntry.Step).copy(title = title, text = recognize(text))))
    }

    @Test
    fun savesANewRecipe() = test(null) { viewModel ->
        assertFalse(viewModel.draft.hasChanges)
        viewModel.onEvent(RecipeEditorEvent.ChangeTitle(" Soup "))
        viewModel.onEvent(RecipeEditorEvent.ChangeServings("4"))
        viewModel.addIngredient { copy(name = "Stock ", from = "1,5", unit = DisplayUnit.LITER, note = recognize("or 1 l and wine ")) }
        viewModel.onEvent(RecipeEditorEvent.SetMain(viewModel.draft.ingredients.last().id, isMain = true))
        viewModel.addIngredient { copy(name = "Carrots", from = "2", to = "3", unit = DisplayUnit.NONE) }
        viewModel.onEvent(RecipeEditorEvent.AddIngredientHeading)
        viewModel.onEvent(RecipeEditorEvent.ChangeEntry(DraftEntry.Heading(viewModel.draft.ingredients.last().id, "To serve")))
        viewModel.addIngredient { copy(name = "Dill", isTextOnly = true, words = "a handful", from = "abandoned") }
        viewModel.onEvent(RecipeEditorEvent.AddIngredient)
        viewModel.addStep("", "Boil for 20 min.")
        assertTrue(viewModel.draft.hasChanges)

        viewModel.onEvent(RecipeEditorEvent.Save)
        assertEquals(listOf<RecipeEditorEffect>(RecipeEditorEffect.Close), effects)
        val recipe = repository.recipes.value.first().recipe!!
        val (stock, carrots, dill) = recipe.ingredients
        assertEquals("Soup" to 4.0, recipe.title to recipe.servings)
        assertEquals(stock.id, recipe.mainIngredientId)
        assertEquals(RecipeIngredient(stock.id, "Stock", Quantity.Amount(1500.0, unit = RecipeUnit.MILLILITER), recognize("or 1 l and wine")), stock)
        assertEquals(Quantity.Amount(2.0, 3.0, RecipeUnit.NONE), carrots.quantity)
        assertEquals(Quantity.TextOnly("a handful"), dill.quantity)
        assertEquals(listOf(null to 2, "To serve" to 1), recipe.ingredientSections.map { it.title to it.ingredients.size })
        assertEquals(listOf(StepSection(null, listOf(RecipeStep("", recognize("Boil for 20 min."))))), recipe.stepSections)
    }

    @Test
    fun openingAndSavingChangesNothing() = test("lasagna") { viewModel ->
        val pasta = viewModel.draft.ingredients.first() as DraftEntry.Ingredient
        assertEquals("1,25" to DisplayUnit.KILOGRAM, pasta.from to pasta.unit)
        assertFalse(viewModel.draft.hasChanges)
        viewModel.onEvent(RecipeEditorEvent.Save)
        assertEquals(lasagna, repository.recipes.value.single().recipe)
        assertEquals(setOf("dinner", "Family"), savedTagIds("lasagna"))
    }

    private fun savedTagIds(recipeId: String) = repository.recipes.value.single { it.id == recipeId }.tags.map { it.id }.toSet()

    @Test
    fun changesTheDescriptionAndTags() = test("lasagna") { viewModel ->
        assertEquals("Baked pasta with a meat sauce." to setOf("dinner", "Family"), viewModel.draft.description to viewModel.draft.tagIds)
        assertEquals(listOf(RecipeTag.Own("Family", "Family")), viewModel.uiState.value.ownTags)
        viewModel.onEvent(RecipeEditorEvent.OpenEntry(RecipeDraft.TAGS_ID))
        assertFalse(viewModel.draft.hasChanges)
        viewModel.onEvent(RecipeEditorEvent.ChangeTag("Family", isChosen = false))
        viewModel.onEvent(RecipeEditorEvent.ChangeTag("italian", isChosen = true))
        viewModel.onEvent(RecipeEditorEvent.ChangeDescription(" For a Sunday. "))
        assertTrue(viewModel.draft.hasChanges)

        viewModel.onEvent(RecipeEditorEvent.Save)
        assertEquals("For a Sunday.", repository.recipes.value.single().recipe?.description)
        assertEquals(setOf("dinner", "italian"), savedTagIds("lasagna"))
    }

    @Test
    fun aRecipeThatIsGoneIsSavedWithItsTags() = test("lasagna") { viewModel ->
        repository.recipes.value = emptyList()
        viewModel.onEvent(RecipeEditorEvent.Save)
        assertEquals(setOf("dinner", "Family"), repository.recipes.value.single().tags.map { it.id }.toSet())
    }

    @Test
    fun keepsWhatWasTypedIfTheRecipeIsGone() = test("lasagna") { viewModel ->
        viewModel.onEvent(RecipeEditorEvent.ChangeTitle("Lasagna al forno"))
        repository.recipes.value = emptyList()
        viewModel.onEvent(RecipeEditorEvent.Save)
        assertEquals("Lasagna al forno", repository.recipes.value.single().title)
    }

    @Test
    fun closesIfThereIsNothingToEdit() = test("missing") {
        assertEquals(listOf<RecipeEditorEffect>(RecipeEditorEffect.Close), effects)
    }

    @Test
    fun pointsOutMistakesOnlyAfterSaving() = test(null) { viewModel ->
        viewModel.addIngredient { copy(from = "2") }
        val nameless = viewModel.draft.ingredients.last().id
        viewModel.addIngredient { copy(name = "Garlic", from = "5", to = "4") }
        val garlic = viewModel.draft.ingredients.last().id
        viewModel.addStep("Title only", "")
        val step = viewModel.draft.steps.last().id
        assertEquals(DraftProblems(), viewModel.uiState.value.problems)

        viewModel.onEvent(RecipeEditorEvent.Save)
        assertEquals(
            DraftProblems(
                hasNoTitle = true,
                hasWrongServings = true,
                entries = mapOf(nameless to setOf(EntryProblem.NO_NAME), garlic to setOf(EntryProblem.WRONG_AMOUNT), step to setOf(EntryProblem.NO_TEXT)),
            ),
            viewModel.uiState.value.problems,
        )
        assertEquals(RecipeEditorEffect.ShowProblem(null), effects.last())

        viewModel.onEvent(RecipeEditorEvent.ChangeTitle("Soup"))
        viewModel.onEvent(RecipeEditorEvent.ChangeServings("0"))
        assertTrue(viewModel.uiState.value.problems.hasWrongServings)
        viewModel.onEvent(RecipeEditorEvent.ChangeServings("2"))
        viewModel.onEvent(RecipeEditorEvent.Save)
        assertEquals(RecipeEditorEffect.ShowProblem(nameless), effects.last())
        assertEquals(nameless, viewModel.draft.openEntryId)
        assertEquals(1, repository.recipes.value.size)

        viewModel.addIngredient { copy(name = "Unfinished") }
        assertEquals(DraftProblems(), viewModel.uiState.value.problems)
    }

    @Test
    fun reordersWithinOneList() = test("lasagna") { viewModel ->
        fun ids() = viewModel.draft.ingredients.map { if (it is DraftEntry.Heading) it.title else it.id }
        viewModel.onEvent(RecipeEditorEvent.MoveEntry("milk", isDown = false))
        assertEquals(listOf("pasta", "garlic", "milk", "Béchamel", "nutmeg"), ids())
        viewModel.onEvent(RecipeEditorEvent.MoveEntryTo("pasta", "nutmeg"))
        assertEquals(listOf("garlic", "milk", "Béchamel", "nutmeg", "pasta"), ids())
        viewModel.onEvent(RecipeEditorEvent.MoveEntry("pasta", isDown = true))
        viewModel.onEvent(RecipeEditorEvent.MoveEntryTo("pasta", viewModel.draft.steps.last().id))
        assertEquals(listOf("garlic", "milk", "Béchamel", "nutmeg", "pasta"), ids())

        viewModel.onEvent(RecipeEditorEvent.Save)
        val sections = repository.recipes.value.single().recipe!!.ingredientSections
        assertEquals(listOf(null to listOf("garlic", "milk"), "Béchamel" to listOf("nutmeg", "pasta")), sections.map { s -> s.title to s.ingredients.map { it.id } })
    }

    @Test
    fun bringsBackARemovedEntry() = test("lasagna") { viewModel ->
        val before = viewModel.draft.ingredients
        viewModel.onEvent(RecipeEditorEvent.RemoveEntry("pasta"))
        assertEquals(before.drop(1), viewModel.draft.ingredients)
        assertNull(viewModel.draft.validMainIngredientId)
        assertEquals(RecipeEditorEffect.OfferUndo, effects.last())
        viewModel.onEvent(RecipeEditorEvent.UndoRemove)
        viewModel.onEvent(RecipeEditorEvent.UndoRemove)
        assertEquals(before, viewModel.draft.ingredients)
        assertEquals("pasta", viewModel.draft.validMainIngredientId)
    }

    @Test
    fun onlyASingleNumberCanBeTheMainAmount() = test("lasagna") { viewModel ->
        val pasta = viewModel.draft.ingredients.first() as DraftEntry.Ingredient
        for (changed in listOf(pasta.copy(to = "2"), pasta.copy(isTextOnly = true), pasta.copy(from = ""))) {
            viewModel.onEvent(RecipeEditorEvent.ChangeEntry(changed))
            assertNull(viewModel.draft.validMainIngredientId)
        }
        // The choice comes back with the amount.
        viewModel.onEvent(RecipeEditorEvent.ChangeEntry(pasta.copy(from = "2")))
        assertEquals("pasta", viewModel.draft.validMainIngredientId)
        viewModel.onEvent(RecipeEditorEvent.ChangeEntry(pasta.copy(to = "2")))
        viewModel.onEvent(RecipeEditorEvent.Save)
        assertNull(repository.recipes.value.single().recipe!!.mainIngredientId)
    }

    private fun pasting(block: suspend TestScope.(RecipeEditorViewModel) -> Unit) = test(null, isFromClipboard = true, block)

    private fun RecipeEditorViewModel.paste(text: String?) = onEvent(RecipeEditorEvent.Paste(text))

    private fun RecipeEditorViewModel.pasteAndContinue(text: String) {
        paste(text)
        onEvent(RecipeEditorEvent.ContinueInEditor(polish))
    }

    private val pasted = """
        # Pea soup
        servings: 4
        ## Ingredients
        - Peas | 1.5 kg | about {200 g} of pods | main
        ### To serve
        - Oil | 2 glugs
        - Salt | to taste
        ## Steps
        1. Boil | Boil {1 l} of water in a 3 l pot.
        2. Finish | Add {some} oil.
    """.trimIndent()

    @Test
    fun waitsForARecipeToPaste() = pasting { viewModel ->
        for (text in listOf(null, "", "Sure! Shall I write the recipe down?")) {
            viewModel.paste(text)
            assertTrue(viewModel.draft.isWaitingForPaste && viewModel.draft.hasPasteFailed)
            assertFalse(viewModel.draft.hasChanges)
        }
        viewModel.pasteAndContinue(pasted)
        assertFalse(viewModel.draft.isWaitingForPaste || viewModel.draft.hasPasteFailed)
        assertTrue(viewModel.draft.hasChanges)
        assertEquals(1, repository.recipes.value.size)
        assertEquals(emptyList(), effects)

        viewModel.onEvent(RecipeEditorEvent.Save)
        val recipe = repository.recipes.value.first { it.recipe != lasagna }.recipe!!
        val (peas, oil, salt) = recipe.ingredients
        assertEquals("Pea soup" to 4.0, recipe.title to recipe.servings)
        assertEquals(Quantity.Amount(1500.0, unit = RecipeUnit.GRAM), peas.quantity)
        assertEquals(recognize("about 200 g of pods"), peas.note)
        assertEquals(peas.id, recipe.mainIngredientId)
        assertEquals(listOf<Quantity>(Quantity.TextOnly("2 glugs"), Quantity.TextOnly("to taste")), listOf(oil.quantity, salt.quantity))
        assertEquals(listOf(null, "To serve"), recipe.ingredientSections.map { it.title })
        assertEquals(recognize("Boil 1 l of water in a 3 l pot.").withScaling(3, false), recipe.stepSections.single().steps.first().text)
    }

    private val tagged = pasted.replace("servings: 4", "servings: 4\ndescription: A light soup.\ntags: dinner, zupa, FAMILY, For work, Autumn, for Work")

    @Test
    fun recognisesPastedTags() = pasting { viewModel ->
        viewModel.paste(tagged)
        val known = listOf(RecipeTag.BuiltIn(BuiltInTag.DINNER), RecipeTag.BuiltIn(BuiltInTag.SOUP), RecipeTag.Own("Family", "Family"))
        assertEquals(PastedTags(known, listOf("For work", "Autumn")), viewModel.uiState.value.previewTags)
        viewModel.onEvent(RecipeEditorEvent.ContinueInEditor(polish))
        assertEquals("A light soup." to setOf("dinner", "soup", "Family"), viewModel.draft.description to viewModel.draft.tagIds)
        assertEquals(listOf("For work", "Autumn"), viewModel.draft.chosenNewTags)
        // Nothing is added before the recipe is saved.
        assertEquals(1, tags.own.value.size)

        viewModel.onEvent(RecipeEditorEvent.ChangeNewTag("Autumn", isChosen = false))
        assertEquals(listOf("For work", "Autumn") to listOf("For work"), viewModel.draft.newTags to viewModel.draft.chosenNewTags)
        viewModel.onEvent(RecipeEditorEvent.Save)
        assertEquals(listOf("Family", "For work"), tags.own.value.map { it.name })
        assertEquals(setOf("dinner", "soup", "Family", "For work"), savedTagIds("new 1"))
    }

    @Test
    fun suggestsTagsForAPastedRecipe() = pasting { viewModel ->
        tags.addTag("For guests", tagNames)
        judge.answer = { _, name -> if (name == "Family") 0.55f else if (name == "Zupa") 0.85f else 0.4f }
        viewModel.pasteAndContinue(pasted)
        assertEquals(listOf("Family", "soup"), viewModel.draft.suggestedTagIds.toList())
        assertFalse(viewModel.draft.isCheckingTags)
        assertTrue(viewModel.draft.tagIds.isEmpty())
    }

    @Test
    fun suggestsTagsForASavedRecipe() {
        tags.own.value += listOf(RecipeTag.Own("Pasta", "Pasta"), RecipeTag.Own("Work", "Work"))
        val asked = mutableListOf<String>()
        judge.answer = { _, name -> asked += name; if (name == "Pasta") 0.9f else 0.1f }
        test("lasagna") { viewModel ->
            // It has "Family" already.
            assertEquals(listOf("Pasta", "Work", "Zupa", "Szybkie (do 30 min)"), asked)
            assertEquals(setOf("Pasta"), viewModel.draft.suggestedTagIds)
            assertEquals(TagCheckMethod.AI, viewModel.draft.tagCheckMethod)
            assertEquals(setOf("dinner", "Family"), viewModel.draft.tagIds)
            assertFalse(viewModel.draft.hasChanges)
        }
    }

    @Test
    fun undoingAPasteStopsTheCheckOfItsTags() = pasting { viewModel ->
        viewModel.onEvent(RecipeEditorEvent.ChangeTitle("Mine"))
        val answer = CompletableDeferred<Float>()
        judge.answer = { _, _ -> answer.await() }
        viewModel.pasteAndContinue(pasted)
        assertTrue(viewModel.draft.isCheckingTags)
        viewModel.onEvent(RecipeEditorEvent.UndoPaste)
        answer.complete(1f)
        assertEquals("Mine" to emptySet<String>(), viewModel.draft.title to viewModel.draft.suggestedTagIds)
        assertFalse(viewModel.draft.isCheckingTags)
    }

    @Test
    fun pastedTagsCanBeLeftOut() = pasting { viewModel ->
        viewModel.paste(tagged)
        viewModel.onEvent(RecipeEditorEvent.ChangeNewTag("Autumn", isChosen = false))
        viewModel.onEvent(RecipeEditorEvent.ChangeNewTag("For work", isChosen = false))
        viewModel.onEvent(RecipeEditorEvent.ChangeNewTag("For work", isChosen = true))
        assertFalse(viewModel.draft.hasChanges)
        // The choice stays for a corrected recipe.
        viewModel.paste(tagged.replace("glugs", "tbsp"))
        viewModel.onEvent(RecipeEditorEvent.ContinueInEditor(polish))
        assertEquals(listOf("For work"), viewModel.draft.newTags)
        viewModel.onEvent(RecipeEditorEvent.Save)
        assertEquals(setOf("dinner", "soup", "Family", "For work"), savedTagIds("new 1"))
    }

    @Test
    fun showsAPreviewUntilTheUserContinues() = pasting { viewModel ->
        viewModel.onEvent(RecipeEditorEvent.ChangeTitle("My soup"))
        val typed = viewModel.draft
        viewModel.paste(tagged)
        viewModel.onEvent(RecipeEditorEvent.ChangeNewTag("Autumn", isChosen = false))
        assertEquals("Pea soup", viewModel.uiState.value.preview?.title)
        assertEquals("My soup", viewModel.draft.title)
        assertEquals(listOf(ImportProblemKind.UNKNOWN_UNIT, ImportProblemKind.NO_AMOUNT_IN_BRACES), viewModel.uiState.value.preview?.problems?.map { it.kind })

        // The problems are still in the clipboard.
        viewModel.paste("KitchenLab found problems in this recipe.")
        assertTrue(viewModel.draft.hasPasteFailed)
        assertEquals("Pea soup", viewModel.uiState.value.preview?.title)
        viewModel.paste(pasted.replace("glugs", "tbsp").replace("{some}", "some"))
        assertFalse(viewModel.draft.hasPasteFailed)
        assertEquals(emptyList(), viewModel.uiState.value.preview?.problems)

        viewModel.onEvent(RecipeEditorEvent.ClosePreview)
        assertNull(viewModel.uiState.value.preview)
        assertEquals(typed, viewModel.draft)
    }

    private fun TestScope.show(viewModel: RecipeEditorViewModel) =
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.receiveShared() }

    @Test
    fun takesSharedRecipesWhileWaiting() = pasting { viewModel ->
        inbox.put("Hello")
        show(viewModel)
        assertTrue(viewModel.draft.hasPasteFailed)
        // The corrected recipe takes the place of the first one.
        for (text in listOf(pasted, pasted.replace("Pea", "Bean"))) {
            inbox.put(text)
            assertEquals(text.lines().first(), "# " + viewModel.uiState.value.preview?.title)
            assertNull(inbox.text.value)
        }
        assertEquals(emptyList(), effects)
    }

    @Test
    fun aSharedRecipeReplacesNothingBeingEdited() = test("lasagna") { viewModel ->
        show(viewModel)
        viewModel.onEvent(RecipeEditorEvent.ChangeTitle("Best lasagna"))
        val edited = viewModel.draft
        inbox.put(pasted)
        assertEquals(edited, viewModel.draft)
        assertEquals(listOf<RecipeEditorEffect>(RecipeEditorEffect.OpenShared), effects)
        // It waits for the editor that is about to open.
        assertEquals(pasted, inbox.text.value)
    }

    @Test
    fun leadsThroughUnclearLines() = pasting { viewModel ->
        viewModel.pasteAndContinue(pasted)
        val oil = viewModel.draft.ingredients[2].id
        val finish = viewModel.draft.steps[1].id
        assertEquals("1,5", (viewModel.draft.ingredients[0] as DraftEntry.Ingredient).from)
        assertEquals(setOf(oil, finish), viewModel.draft.unclearIds)

        viewModel.onEvent(RecipeEditorEvent.ShowUnclear)
        assertEquals(oil, viewModel.draft.openEntryId)
        assertEquals(RecipeEditorEffect.ShowProblem(oil), effects.last())
        assertEquals(setOf(oil, finish), viewModel.draft.unclearIds)
        viewModel.onEvent(RecipeEditorEvent.ShowUnclear)
        assertEquals(finish, viewModel.draft.openEntryId)
        assertEquals(setOf(finish), viewModel.draft.unclearIds)
        viewModel.onEvent(RecipeEditorEvent.ShowUnclear)
        assertEquals(finish, viewModel.draft.openEntryId)
        viewModel.onEvent(RecipeEditorEvent.OpenEntry(null))
        assertEquals(emptySet(), viewModel.draft.unclearIds)
    }

    @Test
    fun pastingOverTypedTextCanBeUndone() = pasting { viewModel ->
        viewModel.onEvent(RecipeEditorEvent.ChangeTitle("My soup"))
        val typed = viewModel.draft
        viewModel.pasteAndContinue(pasted)
        assertEquals("Pea soup", viewModel.draft.title)
        assertEquals(RecipeEditorEffect.OfferUndoPaste, effects.last())
        // A second tap on the button that is about to go away.
        viewModel.pasteAndContinue(pasted)
        assertNull(viewModel.uiState.value.preview)
        viewModel.onEvent(RecipeEditorEvent.UndoPaste)
        assertEquals(typed, viewModel.draft)
    }

    private fun changing(block: suspend TestScope.(RecipeEditorViewModel) -> Unit) = test("lasagna", isFromClipboard = true, block)

    /** The recipe as it is in the prompt. */
    private val RecipeEditorViewModel.written get() = uiState.value.changePrompt!!.substringAfterLast("```\n# ").substringBefore("\n```").let { "# $it" }

    @Test
    fun changesASavedRecipeWithGemini() = changing { viewModel ->
        assertTrue("- Pasta | 1.25 kg | main" in viewModel.written, viewModel.written)
        assertTrue("tags: dinner\n" in viewModel.written)
        assertFalse(viewModel.draft.isCheckingTags || viewModel.draft.hasChanges)

        val answer = viewModel.written.replace("1.25 kg", "1 kg").replace("- Nutmeg | a pinch", "- Pepper | a pinch").replace("tags: dinner", "tags: lunch")
        viewModel.paste(answer)
        val revision = viewModel.uiState.value.revision!!
        assertEquals(1 to 1, revision.changes.changedLines.size to revision.changes.addedLines.size)
        assertEquals(listOf("Nutmeg"), revision.changes.removedIngredients.map { it.name })
        assertEquals(listOf("lunch") to listOf("dinner"), revision.addedTags.map { it.id } to revision.removedTags.map { it.id })
        assertEquals(lasagna, repository.recipes.value.single().recipe)

        viewModel.onEvent(RecipeEditorEvent.ContinueInEditor(polish))
        assertNull(viewModel.uiState.value.changePrompt)
        assertTrue(viewModel.draft.hasChanges)
        viewModel.onEvent(RecipeEditorEvent.Save)
        val saved = repository.recipes.value.single()
        assertEquals("lasagna", saved.id)
        assertEquals(Quantity.Amount(1000.0, unit = RecipeUnit.GRAM), saved.recipe!!.mainAmount)
        assertEquals(lasagna.stepSections, saved.recipe!!.stepSections)
        // Gemini doesn't know the user's own tag.
        assertEquals(setOf("lunch", "Family"), savedTagIds("lasagna"))
    }

    @Test
    fun whatGeminiLeavesOutAroundTheRecipeStays() = changing { viewModel ->
        viewModel.paste(viewModel.written.lines().filterNot { it.startsWith("tags:") || it.startsWith("description:") }.joinToString("\n"))
        assertTrue(viewModel.uiState.value.revision!!.isEmpty)
        viewModel.onEvent(RecipeEditorEvent.ContinueInEditor(polish))
        assertEquals("Baked pasta with a meat sauce." to setOf("dinner", "Family"), viewModel.draft.description to viewModel.draft.tagIds)
    }

    @Test
    fun recipeWithoutAMainIngredientIsNoProblem() {
        repository.recipes.value = listOf(FakeRecipeRepository.saved("lasagna", lasagna.copy(mainIngredientId = null), emptySet()))
        changing { viewModel ->
            viewModel.paste(viewModel.written)
            assertEquals(emptyList(), viewModel.uiState.value.preview?.problems)
            assertTrue(viewModel.uiState.value.revision!!.isEmpty)
        }
    }

    @Test
    fun waitsForGeminisAnswer() = changing { viewModel ->
        val prompt = viewModel.uiState.value.changePrompt
        viewModel.paste("What should be changed?")
        assertTrue(viewModel.draft.hasPasteFailed)
        assertEquals(prompt, viewModel.uiState.value.changePrompt)

        inbox.put(viewModel.written.replace("Lasagna", "Lasagne"))
        show(viewModel)
        assertEquals("Lasagna", viewModel.uiState.value.revision?.changes?.oldTitle)
        viewModel.onEvent(RecipeEditorEvent.ClosePreview)
        assertEquals(prompt, viewModel.uiState.value.changePrompt)
        assertFalse(viewModel.draft.hasChanges)
    }

    @Test
    fun newRecipeHasNothingToCompare() = pasting { viewModel ->
        viewModel.paste(pasted)
        assertNull(viewModel.uiState.value.revision)
        assertNull(viewModel.uiState.value.changePrompt)
    }
}
