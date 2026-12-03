package com.example.mobile41

import android.os.Bundle
import android.text.InputType
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import android.widget.Button
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
class DiaryActivity : AppCompatActivity() {

    private lateinit var diary: XlsDiaryStorage
    private lateinit var prefs: PrefsStorage
    private lateinit var listView: ListView
    private lateinit var tvSummary: TextView
    private lateinit var adapter: ArrayAdapter<String>
    private var entries: List<DiaryEntry> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_diary)

        diary = XlsDiaryStorage(this)
        prefs = PrefsStorage(this)
        listView = findViewById(R.id.listDiary)
        tvSummary = findViewById(R.id.tvSummary)

        adapter = ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, mutableListOf<String>())
        listView.adapter = adapter

        listView.setOnItemClickListener { _, _, position, _ -> showGramsDialog(position) }

        listView.setOnItemLongClickListener { _, _, position, _ ->
            AlertDialog.Builder(this)
                .setTitle("Удалить запись?")
                .setPositiveButton("Удалить") { _, _ ->
                    diary.removeAt(position)
                    refresh()
                }
                .setNegativeButton("Отмена", null)
                .show()
            true
        }
        findViewById<Button>(R.id.btnBack).setOnClickListener {
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    private fun refresh() {
        entries = diary.readAll()
        adapter.clear()
        adapter.addAll(entries.map { "${it.date} · ${it.dishName} · ${it.grams} г · ${it.kcal} ккал" })
        adapter.notifyDataSetChanged()

        val today = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date())
        val todayKcal = entries.filter { it.date == today }.sumOf { it.kcal }
        tvSummary.text = "Сегодня: $todayKcal из ${prefs.readCalorieGoal()} ккал"
    }

    private fun showGramsDialog(position: Int) {
        val input = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_NUMBER
            setText(entries[position].grams.toString())
        }
        AlertDialog.Builder(this)
            .setTitle("Порция, г")
            .setView(input)
            .setPositiveButton("Сохранить") { _, _ ->
                val grams = input.text.toString().toIntOrNull()
                if (grams == null || grams <= 0) {
                    Toast.makeText(this, "Введите порцию в граммах", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                diary.updateGrams(position, grams)
                refresh()
            }
            .setNegativeButton("Отмена", null)
            .show()
    }
}