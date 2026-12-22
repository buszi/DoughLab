package io.buszi.kitchenlab.core.planner.plan.model

import io.buszi.kitchenlab.core.model.topping.Topping
import io.buszi.kitchenlab.core.model.topping.ToppingSet
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ToppingSetDraftTest {

    private val set = ToppingSet("m", "key_m", listOf(Topping("key_cheese", 80.0), Topping("Pepper", 0.0, isStaple = true)))
    private val names = mapOf("key_m" to "Margherita", "key_cheese" to "Cheese")

    private fun nameOf(key: String) = names[key] ?: key
    private fun keyOf(name: String) = names.entries.find { it.value == name }?.key ?: name

    /** A pan of an odd size, where the shown amounts are rounded. */
    private val scale = 1.3404

    private fun draft() = ToppingSetDraft.of(set, scale, ::nameOf) { it.roundToInt().toString() }

    @Test
    fun savingWithoutChangesKeepsExactAmounts() {
        assertEquals(listOf("107", ""), draft().toppings.map { it.grams })
        val saved = draft().toToppingSet(scale, ::keyOf)
        assertEquals(80.0, saved.toppings.first().grams, 1e-9)
        assertEquals(set.toppings.map { it.nameKey to it.isStaple }, saved.toppings.map { it.nameKey to it.isStaple })
        assertEquals("m" to "key_m", saved.id to saved.nameKey)
    }

    @Test
    fun typedAmountsAreForThePanItWasOpenedFrom() {
        val changed = draft().withTopping(0) { it.copy(grams = "134,04", exactGrams = null) }
        assertEquals(100.0, changed.toToppingSet(scale, ::keyOf).toppings.first().grams, 1e-9)
    }

    @Test
    fun needsANameAnIngredientAndSensibleAmounts() {
        assertFalse(ToppingSetDraft().canSave)
        assertFalse(ToppingSetDraft(name = "Mine").canSave)
        assertTrue(ToppingSetDraft(name = "Mine", toppings = listOf(ToppingDraft("Ham"), ToppingDraft())).canSave)
        assertFalse(ToppingSetDraft(name = "Mine", toppings = listOf(ToppingDraft("Ham", "a lot"))).canSave)
        assertFalse(draft().withoutTopping(0).withoutTopping(0).canSave)
    }
}
