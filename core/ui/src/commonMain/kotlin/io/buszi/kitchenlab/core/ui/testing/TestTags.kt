package io.buszi.kitchenlab.core.ui.testing

import androidx.compose.ui.Modifier

/**
 * Exposes `Modifier.testTag` values to UI automation as resource ids. Applied once at the app root;
 * dialogs and bottom sheets have their own semantics tree and need it on their content too.
 */
expect fun Modifier.exposeTestTags(): Modifier
