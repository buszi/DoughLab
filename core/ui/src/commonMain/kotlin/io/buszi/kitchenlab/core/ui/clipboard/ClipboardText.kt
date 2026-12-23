package io.buszi.kitchenlab.core.ui.clipboard

import androidx.compose.ui.platform.Clipboard

/**
 * The copied text, or null if there is none. Android tells the user each time an app reads what another one copied,
 * so call it only when they ask for it.
 */
expect suspend fun Clipboard.readText(): String?

expect suspend fun Clipboard.writeText(text: String)
