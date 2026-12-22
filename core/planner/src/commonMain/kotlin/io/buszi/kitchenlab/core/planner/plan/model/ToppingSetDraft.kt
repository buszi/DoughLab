package io.buszi.kitchenlab.core.planner.plan.model

import io.buszi.kitchenlab.core.model.topping.Topping
import io.buszi.kitchenlab.core.model.topping.ToppingSet
import io.buszi.kitchenlab.core.planner.plan.component.parseGrams
import kotlinx.serialization.Serializable

/**
 * A topping set being edited, with texts as the user sees them and grams for the pizza or pan it was opened from.
 *
 * @property id empty for a new set.
 */
@Serializable
data class ToppingSetDraft(
    val id: String = "",
    val name: String = "",
    val toppings: List<ToppingDraft> = listOf(ToppingDraft()),
) {
    private val filled: List<ToppingDraft> get() = toppings.filter { it.name.isNotBlank() }

    val canSave: Boolean get() = name.isNotBlank() && filled.isNotEmpty() && filled.all { parseGrams(it.grams) != null }

    fun withTopping(index: Int, change: (ToppingDraft) -> ToppingDraft) =
        copy(toppings = toppings.mapIndexed { i, topping -> if (i == index) change(topping) else topping })

    fun withoutTopping(index: Int) = copy(toppings = toppings.filterIndexed { i, _ -> i != index })

    /**
     * @param scale of the pizza or pan the grams are for.
     * @param keyOf the localization key of a name the app knows, or the name itself.
     */
    fun toToppingSet(scale: Double, keyOf: (String) -> String) = ToppingSet(
        id = id,
        nameKey = keyOf(name.trim()),
        toppings = filled.map {
            Topping(keyOf(it.name.trim()), grams = (it.exactGrams ?: parseGrams(it.grams) ?: 0.0) / scale, isStaple = it.isStaple)
        },
    )

    companion object {
        fun of(set: ToppingSet, scale: Double, nameOf: (String) -> String, format: (Double) -> String) = ToppingSetDraft(
            id = set.id,
            name = nameOf(set.nameKey),
            toppings = set.scaled(scale).toppings.map {
                ToppingDraft(nameOf(it.nameKey), if (it.grams > 0) format(it.grams) else "", it.isStaple, exactGrams = it.grams)
            },
        )
    }
}
