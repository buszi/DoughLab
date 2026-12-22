package io.buszi.kitchenlab.core.ui.component

import androidx.compose.runtime.Composable

/**
 * Covers the whole screen, behind the system bars too, and closes only with back. The [content] has to handle all
 * insets, the keyboard's included.
 */
@Composable
expect fun FullScreenDialog(onDismissRequest: () -> Unit, content: @Composable () -> Unit)
