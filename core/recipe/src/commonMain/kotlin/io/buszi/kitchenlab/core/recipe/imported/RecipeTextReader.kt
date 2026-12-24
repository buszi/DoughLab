package io.buszi.kitchenlab.core.recipe.imported

import io.buszi.kitchenlab.core.recipe.model.BuiltInTag
import io.buszi.kitchenlab.core.recipe.model.Quantity

/**
 * Reads the format that the skill in `gemini/kitchenlab-recipe/SKILL.md` writes. Change it only together with the skill.
 *
 * It forgives what gets lost on the way through a chat, such as `#` and list marks. What it can't read is kept as text
 * and marked as [unclear][ImportedLine.isUnclear]. Only what surrounds the recipe is left out. All that should be
 * corrected is listed at once in [ImportedRecipe.problems], so that Gemini can do it in one go.
 */
object RecipeTextReader {

    private class Line(val number: Int, val text: String)

    private class Problems {
        val found = mutableListOf<ImportProblem>()

        fun add(kind: ImportProblemKind, line: Line) {
            found += ImportProblem(kind, line.number, line.text)
        }

        /** Returns whether there were any. */
        fun addAll(kinds: Collection<ImportProblemKind>, line: Line): Boolean {
            kinds.forEach { add(it, line) }
            return kinds.isNotEmpty()
        }
    }

    private val ingredientsMark = Regex("#*\\s*(?:ingredients|składniki)\\s*:?", RegexOption.IGNORE_CASE)
    private val stepsMark = Regex("#*\\s*(?:steps|kroki|przygotowanie)\\s*:?", RegexOption.IGNORE_CASE)
    private val servingsMark = Regex("#*\\s*(?:servings|porcje)\\s*:\\s*(.*)", RegexOption.IGNORE_CASE)
    private val descriptionMark = Regex("#*\\s*(?:description|opis)\\s*:\\s*(.*)", RegexOption.IGNORE_CASE)
    private val tagsMark = Regex("#*\\s*(?:tags|tagi)\\s*:\\s*(.*)", RegexOption.IGNORE_CASE)
    private val heading = Regex("#+\\s*(.*)")
    private val title = Regex("#\\s*([^#].*)")
    private val bullet = Regex("[-*•–]\\s+")
    private val stepNumber = Regex("\\d+[.)]\\s+")

    /** Null if there is no recipe in the text. */
    fun read(text: String): ImportedRecipe? {
        val lines = recipeLines(text)
        // "### Steps" is a section with an unlucky name, unless Gemini wrote all the marks that way.
        val hasOwnMarks = lines.any { it.isListMark && !it.isSection }
        fun Line.startsList() = isListMark && !(hasOwnMarks && isSection)
        val firstList = lines.indexOfFirst { it.startsList() }
        if (firstList < 0) return null

        val (details, before) = lines.take(firstList).filter { it.text.isNotEmpty() }
            .partition { descriptionMark.matches(it.text) || tagsMark.matches(it.text) }
        val servingsLine = before.indexOfLast { servingsMark.matches(it.text) }
        val beforeServings = if (servingsLine < 0) before else before.take(servingsLine)
        val titleLine = beforeServings.lastOrNull { title.matches(it.text) } ?: beforeServings.lastOrNull()
        // Text before the title is the chat. After it, it belongs to the recipe.
        val described = before.filter { it.number > (titleLine?.number ?: 0) && !servingsMark.matches(it.text) }

        val problems = Problems()
        val ingredients = mutableListOf<ImportedLine>()
        val steps = described.mapTo(mutableListOf<ImportedLine>()) { readUnexpectedStep(it, problems) }
        var isInSteps = false
        var isAfterGap = false
        for (line in lines.drop(firstList)) {
            when {
                line.text.isEmpty() -> isAfterGap = true
                line.startsList() -> isInSteps = stepsMark.matches(line.text)
                heading.matches(line.text) -> {
                    val sectionTitle = heading.matchEntire(line.text)!!.groupValues[1]
                    if (sectionTitle.isNotBlank()) (if (isInSteps) steps else ingredients) += ImportedLine.Heading(line.number, sectionTitle)
                }
                isInSteps -> steps.addStep(line, isAfterGap, problems)
                else -> ingredients += readIngredient(line, problems)
            }
            if (line.text.isNotEmpty()) isAfterGap = false
        }
        val recipe = ImportedRecipe(
            title = titleLine?.text?.trimStart('#', ' ').orEmpty(),
            servings = before.getOrNull(servingsLine)?.let { readServings(it.text) }.orEmpty(),
            ingredients = ingredients,
            steps = steps,
            description = details.valuesOf(descriptionMark).filter { it.isNotEmpty() }.joinToString(" "),
        ).withTags(details.valuesOf(tagsMark))
        before.getOrNull(servingsLine)?.let { line ->
            if ((recipe.servings.toIntOrNull() ?: 0) <= 0) problems.add(ImportProblemKind.WRONG_SERVINGS, line)
        }
        problems.addMainIngredients(ingredients, lines)
        return recipe.copy(problems = recipe.missingParts(hasServings = servingsLine >= 0) + problems.found.sortedBy { it.line })
    }

    private fun List<Line>.valuesOf(mark: Regex) = mapNotNull { mark.matchEntire(it.text)?.groupValues?.get(1)?.trim() }

    /** Finds built-in tags by their keys, also if "slow_cooked" was written as "Slow-cooked". */
    private fun ImportedRecipe.withTags(lists: List<String>): ImportedRecipe {
        val written = lists.flatMap { it.split(',', ';') }.map { it.trim(' ', '#', '`', '[', ']', '.') }.filter { it.isNotEmpty() }
        val (known, unknown) = written.map { it to BuiltInTag.fromKey(it.lowercase().replace(Regex("[\\s-]+"), "_")) }.partition { it.second != null }
        return copy(builtInTags = known.mapNotNull { it.second }.toSet(), unknownTags = unknown.map { it.first }.distinctBy { it.lowercase() })
    }

    private fun ImportedRecipe.missingParts(hasServings: Boolean): List<ImportProblem> {
        val items = ingredients.filterIsInstance<ImportedLine.Ingredient>()
        return listOfNotNull(
            ImportProblemKind.NO_TITLE.takeIf { title.isBlank() },
            ImportProblemKind.NO_SERVINGS.takeIf { !hasServings },
            ImportProblemKind.NO_INGREDIENTS.takeIf { items.isEmpty() },
            ImportProblemKind.NO_MAIN_INGREDIENT.takeIf { items.none { it.isMain } && items.any { it.canBeMain } },
            ImportProblemKind.NO_STEPS.takeIf { steps.none { it is ImportedLine.Step } },
        ).map { ImportProblem(it) }
    }

    private fun Problems.addMainIngredients(ingredients: List<ImportedLine>, lines: List<Line>) {
        val marked = ingredients.filter { it is ImportedLine.Ingredient && it.isMain }
        marked.forEachIndexed { index, ingredient ->
            val line = lines.first { it.number == ingredient.number }
            when {
                index > 0 -> add(ImportProblemKind.SEVERAL_MAIN_INGREDIENTS, line)
                !(ingredient as ImportedLine.Ingredient).canBeMain -> add(ImportProblemKind.MAIN_WITHOUT_SINGLE_AMOUNT, line)
            }
        }
    }

    private val Line.isListMark get() = ingredientsMark.matches(text) || stepsMark.matches(text)

    private val Line.isSection get() = text.startsWith("###")

    /** Without the chat around a code block, if the recipe is in one. */
    private fun recipeLines(text: String): List<Line> {
        val blocks = mutableListOf(mutableListOf<Line>())
        text.lines().forEachIndexed { index, line ->
            val cleaned = line.replace("**", "").replace("\\|", "|").replace('\u00A0', ' ').trim()
            if (cleaned.startsWith("```")) blocks += mutableListOf<Line>() else blocks.last() += Line(index + 1, cleaned)
        }
        return blocks.firstOrNull { block -> block.any { it.isListMark } }.orEmpty()
    }

    private fun readServings(line: String): String {
        val written = servingsMark.matchEntire(line)!!.groupValues[1].trim()
        return Regex("\\d+(?:[.,]\\d+)?").findAll(written).singleOrNull()?.value ?: written
    }

    private fun readIngredient(line: Line, problems: Problems): ImportedLine.Ingredient {
        val isListItem = bullet.matchesAt(line.text, 0) || '|' in line.text
        val fields = line.text.replaceFirst(Regex("^${bullet.pattern}"), "").split('|').map { it.trim() }
        val isMain = fields.size > 1 && fields.last().equals("main", ignoreCase = true)
        val rest = fields.drop(1).let { if (isMain) it.dropLast(1) else it }
        val words = rest.firstOrNull().orEmpty()
        val amount = AmountFieldReader.read(words)
        val note = MarkedTextReader.read(rest.drop(1).filter { it.isNotEmpty() }.joinToString(", "))
        val found = listOfNotNull(
            ImportProblemKind.UNEXPECTED_LINE.takeIf { !isListItem },
            ImportProblemKind.NO_NAME.takeIf { fields.first().isEmpty() },
            if (amount == null) AmountFieldReader.problemOf(words) else null,
        ) + note.problems
        return ImportedLine.Ingredient(
            number = line.number,
            name = fields.first(),
            quantity = amount ?: Quantity.TextOnly(words),
            note = note.text,
            isMain = isMain,
            isUnclear = problems.addAll(found, line),
        )
    }

    private fun MutableList<ImportedLine>.addStep(line: Line, isAfterGap: Boolean, problems: Problems) {
        val isNumbered = stepNumber.matchesAt(line.text, 0) || bullet.matchesAt(line.text, 0)
        val last = lastOrNull() as? ImportedLine.Step
        when {
            isNumbered || '|' in line.text -> this += readStep(line, problems)
            // A line of its own can be the end of the chat, so the user should look at it.
            last == null || isAfterGap -> this += readUnexpectedStep(line, problems)
            else -> {
                val more = MarkedTextReader.read(" " + line.text)
                val isMoreUnclear = problems.addAll(more.problems, line)
                this[lastIndex] = last.copy(text = last.text.copy(parts = last.text.parts + more.text.parts), isUnclear = last.isUnclear || isMoreUnclear)
            }
        }
    }

    private fun readStep(line: Line, problems: Problems): ImportedLine.Step {
        val content = line.text.replaceFirst(Regex("^(?:${stepNumber.pattern}|${bullet.pattern})"), "")
        val text = MarkedTextReader.read(content.substringAfter('|').trim())
        val stepTitle = if ('|' in content) content.substringBefore('|').trim() else ""
        val found = listOfNotNull(ImportProblemKind.NO_STEP_TEXT.takeIf { text.text.written.isBlank() }) + text.problems
        return ImportedLine.Step(line.number, stepTitle, text.text, isUnclear = problems.addAll(found, line))
    }

    private fun readUnexpectedStep(line: Line, problems: Problems): ImportedLine.Step {
        problems.add(ImportProblemKind.UNEXPECTED_LINE, line)
        return readStep(line, problems).copy(isUnclear = true)
    }
}
