package com.example.mobile41

import android.content.Context
import java.io.File
class CsvDishStorage(context: Context) {

    private val file = File(context.filesDir, "dishes.csv")

    fun saveAll(dishes: List<Dish>) {
        file.bufferedWriter().use { w ->
            w.write("name,calories,ingredients,description,note")
            w.newLine()
            dishes.forEach { d ->
                val line = listOf(d.name, d.calories.toString(), d.ingredients, d.description, d.note)
                    .joinToString(",") { quote(it) }
                w.write(line)
                w.newLine()
            }
        }
    }
    fun readAll(): MutableList<Dish> {
        if (!file.exists()) return mutableListOf()
        return file.readLines()
            .drop(1)
            .filter { it.isNotBlank() }
            .mapNotNull { line ->
                val f = parseLine(line)
                if (f.size < 5) return@mapNotNull null
                val calories = f[1].toIntOrNull() ?: return@mapNotNull null
                Dish(f[0], calories, f[2], f[3], f[4])
            }
            .toMutableList()
    }

    private fun quote(s: String): String =
        "\"" + s.replace("\"", "\"\"").replace("\n", " ") + "\""

    private fun parseLine(line: String): List<String> {
        val fields = mutableListOf<String>()
        val sb = StringBuilder()
        var quoted = false
        var i = 0
        while (i < line.length) {
            val c = line[i]
            when {
                quoted && c == '"' && i + 1 < line.length && line[i + 1] == '"' -> {
                    sb.append('"'); i++
                }
                c == '"' -> quoted = !quoted
                c == ',' && !quoted -> {
                    fields.add(sb.toString()); sb.clear()
                }
                else -> sb.append(c)
            }
            i++
        }
        fields.add(sb.toString())
        return fields
    }
}