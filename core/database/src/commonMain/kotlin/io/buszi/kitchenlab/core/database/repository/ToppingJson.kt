package io.buszi.kitchenlab.core.database.repository

import io.buszi.kitchenlab.core.model.topping.Topping
import io.buszi.kitchenlab.core.model.topping.ToppingSet
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

/** How toppings are stored in the database. New fields need defaults. */
internal object ToppingJson {
    private val json = Json {
        encodeDefaults = true
        ignoreUnknownKeys = true
    }
    private val sets = ListSerializer(ToppingSet.serializer())
    private val toppings = ListSerializer(Topping.serializer())

    fun encodeSets(value: List<ToppingSet>): String = json.encodeToString(sets, value)

    fun decodeSets(text: String): List<ToppingSet> = json.decodeFromString(sets, text)

    fun encodeToppings(value: List<Topping>): String = json.encodeToString(toppings, value)

    fun decodeToppings(text: String): List<Topping> = json.decodeFromString(toppings, text)
}
