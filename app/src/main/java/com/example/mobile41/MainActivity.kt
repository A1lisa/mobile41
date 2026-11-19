package com.example.mobile41

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    private val catalog = DishCatalog()

    private lateinit var etName: EditText
    private lateinit var etCalories: EditText
    private lateinit var etIngredients: EditText
    private lateinit var etDescription: EditText
    private lateinit var etIndex: EditText
    private lateinit var tvCatalog: TextView

    private val detailLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val index = result.data?.getIntExtra("index", -1) ?: -1
            val note = result.data?.getStringExtra("note") ?: ""
            catalog.get(index)?.note = note
            tvCatalog.text = catalog.format()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        etName = findViewById(R.id.etName)
        etCalories = findViewById(R.id.etCalories)
        etIngredients = findViewById(R.id.etIngredients)
        etDescription = findViewById(R.id.etDescription)
        etIndex = findViewById(R.id.etIndex)
        tvCatalog = findViewById(R.id.tvCatalog)

        findViewById<Button>(R.id.btnAdd).setOnClickListener { addDish() }
        findViewById<Button>(R.id.btnOpen).setOnClickListener { openDish() }

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)
        bottomNav.selectedItemId = R.id.nav_catalog
        bottomNav.setOnItemSelectedListener { item ->
            if (item.itemId == R.id.nav_about) {
                startActivity(Intent(this, AboutActivity::class.java))
            }
            true
        }
    }

    private fun addDish() {
        val ok = catalog.add(
            etName.text.toString(),
            etCalories.text.toString(),
            etIngredients.text.toString(),
            etDescription.text.toString()
        )
        if (ok) {
            tvCatalog.text = catalog.format()
            etName.text.clear()
            etCalories.text.clear()
            etIngredients.text.clear()
            etDescription.text.clear()
        } else {
            Toast.makeText(this, "Введите название и целую калорийность ≥ 0", Toast.LENGTH_SHORT).show()
        }
    }

    private fun openDish() {
        val index = (etIndex.text.toString().toIntOrNull() ?: 0) - 1
        val dish = catalog.get(index)
        if (dish == null) {
            Toast.makeText(this, "Блюдо с таким номером не найдено", Toast.LENGTH_SHORT).show()
            return
        }

        val intent = Intent(this, DetailActivity::class.java)
            .putExtra("index", index)
            .putExtra("name", dish.name)
            .putExtra("calories", dish.calories)
            .putExtra("ingredients", dish.ingredients)
            .putExtra("description", dish.description)
            .putExtra("note", dish.note)
        detailLauncher.launch(intent)
    }
}