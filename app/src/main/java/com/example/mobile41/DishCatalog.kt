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

    fun get(index: Int): Dish? = dishes.getOrNull(index)

    fun format(): String =
        if (dishes.isEmpty()) "Каталог пока пуст"
        else dishes.mapIndexed { i, d ->
            "${i + 1}. ${d.name}\n" +
                    "   Калорийность: ${d.calories} ккал/100 г\n" +
                    "   Состав: ${d.ingredients.ifEmpty { "—" }}\n" +
                    "   Описание: ${d.description.ifEmpty { "—" }}" +
                    if (d.note.isNotEmpty()) "\n   Заметка: ${d.note}" else ""
        }.joinToString("\n\n")

}