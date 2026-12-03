package com.example.mobile41

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DetailActivity : AppCompatActivity() {

    private lateinit var diary: XlsDiaryStorage

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)
        diary = XlsDiaryStorage(this)

        val index = intent.getIntExtra("index", -1)
        val name = intent.getStringExtra("name").orEmpty()
        val calories = intent.getIntExtra("calories", 0)

        val tvInfo = findViewById<TextView>(R.id.tvInfo)
        val etNote = findViewById<EditText>(R.id.etNote)
        val etPortion = findViewById<EditText>(R.id.etPortion)

        tvInfo.text = "$name\n" +
                "Калорийность: $calories ккал/100 г\n" +
                "Состав: ${intent.getStringExtra("ingredients")}\n" +
                "Описание: ${intent.getStringExtra("description")}"
        etNote.setText(intent.getStringExtra("note"))

        findViewById<Button>(R.id.btnDiary).setOnClickListener {
            val grams = etPortion.text.toString().toIntOrNull()
            if (grams == null || grams <= 0) {
                Toast.makeText(this, "Введите порцию в граммах", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val date = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date())
            diary.add(DiaryEntry(date, name, grams, calories))
            Toast.makeText(this, "Добавлено в дневник", Toast.LENGTH_SHORT).show()
        }

        findViewById<Button>(R.id.btnSave).setOnClickListener {
            val result = Intent()
                .putExtra("index", index)
                .putExtra("note", etNote.text.toString())
            setResult(RESULT_OK, result)
            finish()
        }
    }
}