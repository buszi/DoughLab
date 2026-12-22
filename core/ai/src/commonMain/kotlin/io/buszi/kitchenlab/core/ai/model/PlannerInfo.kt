package io.buszi.kitchenlab.core.ai.model

import kotlinx.serialization.Serializable

/** @property category lowercase, e.g. "pizza". */
@Serializable
data class PlannerInfo(val id: String, val title: String, val description: String, val category: String)
