package io.buszi.kitchenlab.feature.recipes.editor.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.recipe.imported.ImportProblem
import io.buszi.kitchenlab.core.recipe.imported.ImportProblemKind
import io.buszi.kitchenlab.core.ui.component.ButtonIcon
import io.buszi.kitchenlab.core.ui.component.ListSegment
import io.buszi.kitchenlab.core.ui.component.SegmentedList
import io.buszi.kitchenlab.core.ui.component.ShapeIcon
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.core.ui.theme.tabular
import io.buszi.kitchenlab.feature.recipes.component.StatusLabel
import io.buszi.kitchenlab.feature.recipes.format.problemText
import io.buszi.kitchenlab.feature.recipes.look.colors
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.ic_copy
import io.buszi.kitchenlab.feature.recipes.resources.ic_problem
import io.buszi.kitchenlab.feature.recipes.resources.preview_copy_hint
import io.buszi.kitchenlab.feature.recipes.resources.preview_copy_problems
import io.buszi.kitchenlab.feature.recipes.resources.preview_problems
import io.buszi.kitchenlab.feature.recipes.resources.problem_line
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/** Lists what is wrong with a pasted recipe, and copies it for Gemini to correct. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun ProblemsCard(problems: List<ImportProblem>, onCopy: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = colors.tertiaryContainer, contentColor = colors.onTertiaryContainer) {
        Column(Modifier.padding(Spacing.cardPadding), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                ShapeIcon(painterResource(Res.drawable.ic_problem), colors.tertiary, colors.onTertiary)
                Text(
                    text = pluralStringResource(Res.plurals.preview_problems, problems.size, problems.size),
                    modifier = Modifier.weight(1f).semantics { heading() }.testTag("problem_count"),
                    style = MaterialTheme.typography.titleLarge,
                )
            }
            SegmentedList {
                problems.forEachIndexed { index, problem ->
                    key(index) { ListSegment(index, problems.size) { ProblemItem(problem, Modifier.testTag("problem_$index")) } }
                }
            }
            Text(stringResource(Res.string.preview_copy_hint), style = MaterialTheme.typography.bodyMedium)
            Button(
                onClick = onCopy,
                shapes = ButtonDefaults.shapes(),
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag("btn_copy_problems"),
                colors = ButtonDefaults.buttonColors(colors.tertiary, colors.onTertiary),
            ) {
                ButtonIcon(Res.drawable.ic_copy)
                Text(stringResource(Res.string.preview_copy_problems))
            }
        }
    }
}

@Composable
private fun ProblemItem(problem: ImportProblem, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth().semantics(mergeDescendants = true) {}.padding(horizontal = Spacing.cardPadding, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        problem.line?.let {
            StatusLabel(stringResource(Res.string.problem_line, it), MaterialTheme.colorScheme.tertiaryContainer, MaterialTheme.colorScheme.onTertiaryContainer)
        }
        problem.written?.let { Text(it, style = MaterialTheme.typography.titleSmall.tabular()) }
        Text(problemText(problem.kind), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@PreviewLightDark
@Composable
private fun ProblemsCardPreview() {
    val problems = listOf(ImportProblem(ImportProblemKind.NO_SERVINGS), ImportProblem(ImportProblemKind.UNKNOWN_UNIT, 7, "- Oil | 2 glugs"))
    PreviewSurface { ProblemsCard(problems, {}, Modifier.padding(16.dp)) }
}
