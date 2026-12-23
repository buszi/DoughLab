package io.buszi.kitchenlab.feature.recipes.editor.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.recipe.imported.ImportProblem
import io.buszi.kitchenlab.core.recipe.imported.ImportProblemKind
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.core.ui.theme.tabular
import io.buszi.kitchenlab.feature.recipes.format.problemText
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.ic_copy
import io.buszi.kitchenlab.feature.recipes.resources.preview_copy_hint
import io.buszi.kitchenlab.feature.recipes.resources.preview_copy_problems
import io.buszi.kitchenlab.feature.recipes.resources.preview_problems
import io.buszi.kitchenlab.feature.recipes.resources.problem_line
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/** Lists what is wrong with a pasted recipe, and copies it for Gemini to correct. */
@Composable
internal fun ProblemsCard(problems: List<ImportProblem>, onCopy: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.tertiaryContainer,
        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
    ) {
        Column(Modifier.padding(Spacing.cardPadding), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = pluralStringResource(Res.plurals.preview_problems, problems.size, problems.size),
                modifier = Modifier.semantics { heading() }.testTag("problem_count"),
                style = MaterialTheme.typography.titleMedium,
            )
            problems.forEachIndexed { index, problem -> ProblemItem(problem, Modifier.testTag("problem_$index")) }
            Text(stringResource(Res.string.preview_copy_hint), style = MaterialTheme.typography.bodyMedium)
            Button(
                onClick = onCopy,
                modifier = Modifier.fillMaxWidth().heightIn(min = Spacing.minTouchTarget).testTag("btn_copy_problems"),
                colors = ButtonDefaults.buttonColors(MaterialTheme.colorScheme.onTertiaryContainer, MaterialTheme.colorScheme.tertiaryContainer),
            ) {
                Icon(painterResource(Res.drawable.ic_copy), contentDescription = null)
                Text(stringResource(Res.string.preview_copy_problems), Modifier.padding(start = 8.dp))
            }
        }
    }
}

@Composable
private fun ProblemItem(problem: ImportProblem, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth().semantics(mergeDescendants = true) {}) {
        problem.line?.let { Text(stringResource(Res.string.problem_line, it), style = MaterialTheme.typography.labelMedium.tabular()) }
        problem.written?.let { Text(it, style = MaterialTheme.typography.titleSmall.tabular()) }
        Text(problemText(problem.kind), style = MaterialTheme.typography.bodyMedium)
    }
}

@PreviewLightDark
@Composable
private fun ProblemsCardPreview() {
    val problems = listOf(ImportProblem(ImportProblemKind.NO_SERVINGS), ImportProblem(ImportProblemKind.UNKNOWN_UNIT, 7, "- Oil | 2 glugs"))
    PreviewSurface { ProblemsCard(problems, {}, Modifier.padding(16.dp)) }
}
