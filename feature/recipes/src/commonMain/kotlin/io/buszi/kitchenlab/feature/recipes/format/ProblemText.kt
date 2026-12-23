package io.buszi.kitchenlab.feature.recipes.format

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.recipe.imported.ImportProblem
import io.buszi.kitchenlab.core.recipe.imported.ImportProblemKind
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.problem_amount
import io.buszi.kitchenlab.feature.recipes.resources.problem_brace
import io.buszi.kitchenlab.feature.recipes.resources.problem_brace_content
import io.buszi.kitchenlab.feature.recipes.resources.problem_main_amount
import io.buszi.kitchenlab.feature.recipes.resources.problem_message_general
import io.buszi.kitchenlab.feature.recipes.resources.problem_message_line
import io.buszi.kitchenlab.feature.recipes.resources.problem_message_start
import io.buszi.kitchenlab.feature.recipes.resources.problem_no_ingredients
import io.buszi.kitchenlab.feature.recipes.resources.problem_no_main
import io.buszi.kitchenlab.feature.recipes.resources.problem_no_name
import io.buszi.kitchenlab.feature.recipes.resources.problem_no_servings
import io.buszi.kitchenlab.feature.recipes.resources.problem_no_step_text
import io.buszi.kitchenlab.feature.recipes.resources.problem_no_steps
import io.buszi.kitchenlab.feature.recipes.resources.problem_no_title
import io.buszi.kitchenlab.feature.recipes.resources.problem_several_main
import io.buszi.kitchenlab.feature.recipes.resources.problem_unexpected
import io.buszi.kitchenlab.feature.recipes.resources.problem_unit
import io.buszi.kitchenlab.feature.recipes.resources.problem_wrong_servings
import org.jetbrains.compose.resources.stringResource

/** What is wrong, in a sentence that both the user and Gemini can act on. */
@Composable
internal fun problemText(kind: ImportProblemKind): String = stringResource(
    when (kind) {
        ImportProblemKind.NO_TITLE -> Res.string.problem_no_title
        ImportProblemKind.NO_SERVINGS -> Res.string.problem_no_servings
        ImportProblemKind.WRONG_SERVINGS -> Res.string.problem_wrong_servings
        ImportProblemKind.NO_INGREDIENTS -> Res.string.problem_no_ingredients
        ImportProblemKind.NO_STEPS -> Res.string.problem_no_steps
        ImportProblemKind.NO_MAIN_INGREDIENT -> Res.string.problem_no_main
        ImportProblemKind.SEVERAL_MAIN_INGREDIENTS -> Res.string.problem_several_main
        ImportProblemKind.MAIN_WITHOUT_SINGLE_AMOUNT -> Res.string.problem_main_amount
        ImportProblemKind.NO_NAME -> Res.string.problem_no_name
        ImportProblemKind.UNREADABLE_AMOUNT -> Res.string.problem_amount
        ImportProblemKind.UNKNOWN_UNIT -> Res.string.problem_unit
        ImportProblemKind.NO_STEP_TEXT -> Res.string.problem_no_step_text
        ImportProblemKind.UNPAIRED_BRACE -> Res.string.problem_brace
        ImportProblemKind.NO_AMOUNT_IN_BRACES -> Res.string.problem_brace_content
        ImportProblemKind.UNEXPECTED_LINE -> Res.string.problem_unexpected
    },
)

/** A message for the chat with Gemini. It quotes the lines, since Gemini doesn't count them reliably. */
@Composable
internal fun problemsMessage(problems: List<ImportProblem>): String {
    val listed = problems.map { problem ->
        val text = problemText(problem.kind)
        val line = problem.line
        if (line == null) {
            stringResource(Res.string.problem_message_general, text)
        } else {
            stringResource(Res.string.problem_message_line, line, problem.written.orEmpty(), text)
        }
    }
    return stringResource(Res.string.problem_message_start) + "\n\n" + listed.joinToString("\n")
}

@PreviewLightDark
@Composable
private fun ProblemsMessagePreview() {
    val problems = listOf(ImportProblem(ImportProblemKind.NO_SERVINGS), ImportProblem(ImportProblemKind.UNKNOWN_UNIT, 7, "- Oil | 2 glugs"))
    PreviewSurface { Text(problemsMessage(problems), Modifier.padding(16.dp)) }
}
