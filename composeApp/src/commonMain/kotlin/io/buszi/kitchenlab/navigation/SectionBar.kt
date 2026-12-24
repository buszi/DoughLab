package io.buszi.kitchenlab.navigation

import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ShortNavigationBar
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.ShortNavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.PreviewLightDark
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SectionBar(selected: AppSection, onSelect: (AppSection) -> Unit, modifier: Modifier = Modifier) {
    ShortNavigationBar(modifier) {
        for (section in AppSection.entries) {
            ShortNavigationBarItem(
                selected = section == selected,
                onClick = { onSelect(section) },
                icon = { Icon(painterResource(section.icon), contentDescription = null) },
                modifier = Modifier.testTag(section.testTag),
                colors = ShortNavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                    selectedTextColorTopIconPosition = MaterialTheme.colorScheme.onSurface,
                    selectedIndicatorColor = MaterialTheme.colorScheme.primary,
                ),
                label = { Text(stringResource(section.title)) },
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun SectionBarPreview() {
    PreviewSurface { SectionBar(AppSection.DOUGH, onSelect = {}) }
}
