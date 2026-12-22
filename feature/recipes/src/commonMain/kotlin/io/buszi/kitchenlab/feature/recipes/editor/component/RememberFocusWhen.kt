package io.buszi.kitchenlab.feature.recipes.editor.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.focus.FocusRequester

/** Attach it to a field that should get the focus when it first shows, if [isWanted]. */
@Composable
internal fun rememberFocusWhen(isWanted: Boolean): FocusRequester {
    val requester = remember { FocusRequester() }
    LaunchedEffect(requester) { if (isWanted) requester.requestFocus() }
    return requester
}
