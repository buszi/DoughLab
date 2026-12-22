package io.buszi.kitchenlab.core.ai.model

import kotlinx.serialization.Serializable

@Serializable
data class PlanChecklist(val planId: String, val planTitle: String, val items: List<ChecklistItem>)
