package io.buszi.kitchenlab.feature.home.model

import kotlinx.serialization.Serializable

/** @property tab null until the plans are loaded for the first time, because they decide where to start. */
@Serializable
data class HomeSelection(val tab: HomeTab? = null)
