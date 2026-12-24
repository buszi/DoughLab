package io.buszi.kitchenlab.core.ui.component

import androidx.compose.runtime.Composable

/**
 * Covers the whole screen, behind the system bars too, and closes only with back. The [content] has to handle all
 * insets, the keyboard's included.
 *
 * @param isAlwaysDark whether the content is dark in both themes, so that the icons in the system bars must be white.
 */
@Composable
expect fun FullScreenDialog(onDismissRequest: () -> Unit, isAlwaysDark: Boolean = false, content: @Composable () -> Unit)
