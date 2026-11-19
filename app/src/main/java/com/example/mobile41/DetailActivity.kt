package com.example.mobile41

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class DetailActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)

        val index = intent.getIntExtra("index", -1)
        val tvInfo = findViewById<TextView>(R.id.tvInfo)
        val etNote = findViewById<EditText>(R.id.etNote)

        tvInfo.text = "${intent.getStringExtra("name")}\n" +
                "Калорийность: ${intent.getIntExtra("calories", 0)} ккал/100 г\n" +
                "Состав: ${intent.getStringExtra("ingredients")}\n" +
                "Описание: ${intent.getStringExtra("description")}"
        etNote.setText(intent.getStringExtra("note"))

        findViewById<Button>(R.id.btnSave).setOnClickListener {
            val result = Intent()
                .putExtra("index", index)
                .putExtra("note", etNote.text.toString())
            setResult(RESULT_OK, result)
            finish()
        }
    }
}