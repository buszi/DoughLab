package io.buszi.kitchenlab.feature.settings.trash.component

import androidx.compose.runtime.Composable
import io.buszi.kitchenlab.core.database.trash.ItemType
import io.buszi.kitchenlab.core.sync.trash.TrashProblem
import io.buszi.kitchenlab.core.ui.format.rememberDateFormat
import io.buszi.kitchenlab.feature.settings.resources.Res
import io.buszi.kitchenlab.feature.settings.resources.trash_gone
import io.buszi.kitchenlab.feature.settings.resources.trash_item_text
import io.buszi.kitchenlab.feature.settings.resources.trash_name_taken
import io.buszi.kitchenlab.feature.settings.resources.trash_type_bake
import io.buszi.kitchenlab.feature.settings.resources.trash_type_photo
import io.buszi.kitchenlab.feature.settings.resources.trash_type_plan
import io.buszi.kitchenlab.feature.settings.resources.trash_type_planned_recipe
import io.buszi.kitchenlab.feature.settings.resources.trash_type_recipe
import io.buszi.kitchenlab.feature.settings.resources.trash_type_tag
import io.buszi.kitchenlab.feature.settings.resources.trash_type_topping_set
import io.buszi.kitchenlab.feature.settings.sync.component.failureText
import io.buszi.kitchenlab.feature.settings.trash.model.TrashItemUi
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun typeText(type: ItemType): String = stringResource(
    when (type) {
        ItemType.RECIPE -> Res.string.trash_type_recipe
        ItemType.PLANNED_RECIPE -> Res.string.trash_type_planned_recipe
        ItemType.PLAN -> Res.string.trash_type_plan
        ItemType.BAKE -> Res.string.trash_type_bake
        ItemType.TOPPING_SET -> Res.string.trash_type_topping_set
        ItemType.TAG -> Res.string.trash_type_tag
        ItemType.PHOTO -> Res.string.trash_type_photo
    },
)

@Composable
internal fun nameOf(item: TrashItemUi): String = item.name ?: typeText(item.type)

/** "Recipe · deleted Sat 26 Dec" */
@Composable
internal fun deletedText(item: TrashItemUi): String =
    stringResource(Res.string.trash_item_text, typeText(item.type), rememberDateFormat().day(item.deletedAt))

@Composable
internal fun problemText(problem: TrashProblem): String = when (problem) {
    TrashProblem.NameTaken -> stringResource(Res.string.trash_name_taken)
    TrashProblem.Gone -> stringResource(Res.string.trash_gone)
    is TrashProblem.Server -> failureText(problem.reason)
}
