package io.buszi.kitchenlab.core.ui.theme

import androidx.compose.ui.text.TextStyle

/** Equal-width digits. Use for every weight, percentage, temperature and time so values don't jitter. */
fun TextStyle.tabular(): TextStyle = copy(fontFeatureSettings = "tnum")
