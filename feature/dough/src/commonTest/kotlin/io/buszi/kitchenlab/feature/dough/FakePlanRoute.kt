package io.buszi.kitchenlab.feature.dough

import androidx.navigation3.runtime.NavKey

internal data class FakePlanRoute(val planId: String, val showTimeline: Boolean = false) : NavKey
