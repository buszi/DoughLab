package io.buszi.kitchenlab.core.math.topping

import io.buszi.kitchenlab.core.model.ingredient.IngredientItem
import io.buszi.kitchenlab.core.model.ingredient.IngredientRole
import io.buszi.kitchenlab.core.model.topping.Topping
import io.buszi.kitchenlab.core.model.topping.ToppingSet
import kotlin.test.Test
import kotlin.test.assertEquals

class ShoppingListTest {

    private val margherita = ToppingSet("m", "Margherita", listOf(Topping("cheese", 80.0), Topping("Basil", 2.0), Topping("oil", 7.0, isStaple = true)))
    private val ham = ToppingSet("h", "Ham", listOf(Topping("cheese", 60.0), Topping("ham", 35.0), Topping(" basil ", 0.0)))

    private fun List<IngredientItem>.amounts() = associate { it.nameKey to it.amountGrams }

    @Test
    fun addsUpAllPizzasWithoutStaples() {
        val list = shoppingList(listOf(margherita, margherita, ham), listOf(1.0, 1.0, 1.0))
        assertEquals(mapOf("cheese" to 220.0, "Basil" to 4.0, "ham" to 35.0), list.amounts())
    }

    @Test
    fun scalesEachPanByItself() {
        val list = shoppingList(listOf(margherita, ham), listOf(2.0, 0.5))
        assertEquals(mapOf("cheese" to 190.0, "Basil" to 4.0, "ham" to 17.5), list.amounts())
    }

    @Test
    fun changedToppingsKeepTicksUnlessMoreIsNeeded() {
        val scales = listOf(1.0, 1.0)
        val drinks = IngredientItem("drinks", "Drinks", amountGrams = 0.0, role = IngredientRole.OTHER, isChecked = true)
        val bought = shoppingList(listOf(margherita, ham), scales).map { it.copy(id = it.nameKey, isChecked = true) } + drinks

        val less = bought.withToppings(listOf(ham, ham), scales)
        assertEquals(listOf("cheese" to true, "ham" to false, "Drinks" to true), less.filter { it.nameKey != " basil " }.map { it.nameKey to it.isChecked })
        assertEquals("cheese", less.first().id)

        val more = bought.withToppings(listOf(margherita, margherita), scales)
        assertEquals(listOf("cheese" to false, "Basil" to false, "Drinks" to true), more.map { it.nameKey to it.isChecked })
    }

    @Test
    fun countsPizzasThatNeedAnIngredient() {
        val toppings = listOf(margherita, ham, margherita)
        assertEquals(listOf(3, 1, 0), listOf("cheese", "ham", "oil").map { toppings.countWith(it) })
    }
}
