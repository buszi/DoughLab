package io.buszi.kitchenlab.core.ui.permission

import androidx.compose.runtime.Composable

/**
 * Returns a function that asks the user to allow notifications.
 *
 * @param onResult receives whether they are allowed, right away if the user has already decided.
 */
@Composable
expect fun rememberNotificationPermissionRequest(onResult: (isGranted: Boolean) -> Unit): () -> Unit
