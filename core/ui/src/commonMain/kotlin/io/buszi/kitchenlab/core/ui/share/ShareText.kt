package io.buszi.kitchenlab.core.ui.share

import androidx.compose.runtime.Composable

/** Returns a function that lets the user pick an app to send a text to. Notes apps use the title as the title of the note. */
@Composable
expect fun rememberShareText(): (title: String, text: String) -> Unit
