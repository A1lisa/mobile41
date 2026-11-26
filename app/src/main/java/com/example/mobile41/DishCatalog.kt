package com.example.mobile41

data class Dish(
    val name: String,
    val calories: Int,
    val ingredients: String,
    val description: String,
    var note: String = ""
)

class DishCatalog {
    val dishes = mutableListOf<Dish>()

    fun add(name: String, caloriesText: String, ingredients: String, description: String): Boolean {
        val calories = caloriesText.trim().toIntOrNull()
        if (name.isBlank() || calories == null || calories < 0) return false
        dishes.add(Dish(name.trim(), calories, ingredients.trim(), description.trim()))
        return true
    }

    fun update(index: Int, name: String, caloriesText: String, ingredients: String, description: String): Boolean {
        val calories = caloriesText.trim().toIntOrNull()
        if (index !in dishes.indices || name.isBlank() || calories == null || calories < 0) return false
        dishes[index] = dishes[index].copy(
            name = name.trim(),
            calories = calories,
            ingredients = ingredients.trim(),
            description = description.trim()
        )
        return true
    }

    fun get(index: Int): Dish? = dishes.getOrNull(index)

    fun removeAt(index: Int) {
        if (index in dishes.indices) dishes.removeAt(index)
    }
}