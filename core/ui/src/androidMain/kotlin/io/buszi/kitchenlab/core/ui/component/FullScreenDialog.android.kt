package io.buszi.kitchenlab.core.ui.component

import android.view.WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS
import android.view.WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider

@Composable
actual fun FullScreenDialog(onDismissRequest: () -> Unit, isAlwaysDark: Boolean, content: @Composable () -> Unit) {
    val properties = DialogProperties(dismissOnClickOutside = false, usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    Dialog(onDismissRequest, properties) {
        val window = (LocalView.current.parent as? DialogWindowProvider)?.window
        val isDark = isAlwaysDark || isSystemInDarkTheme()
        // A dialog has a window of its own, which starts with white icons in the system bars.
        SideEffect {
            val lightBars = APPEARANCE_LIGHT_STATUS_BARS or APPEARANCE_LIGHT_NAVIGATION_BARS
            window?.insetsController?.setSystemBarsAppearance(if (isDark) 0 else lightBars, lightBars)
        }
        content()
    }
}
