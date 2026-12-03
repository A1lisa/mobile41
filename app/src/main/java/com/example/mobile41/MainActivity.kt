package com.example.mobile41

import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    private val catalog = DishCatalog()
    private lateinit var adapter: DishAdapter
    private lateinit var csv: CsvDishStorage
    private lateinit var prefs: PrefsStorage
    private lateinit var tvGoal: TextView

    private val detailLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val index = result.data?.getIntExtra("index", -1) ?: -1
            val note = result.data?.getStringExtra("note") ?: ""
            val dish = catalog.get(index) ?: return@registerForActivityResult
            dish.note = note
            adapter.notifyItemChanged(index)
            persist()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        csv = CsvDishStorage(this)
        prefs = PrefsStorage(this)
        catalog.dishes.addAll(csv.readAll())   // R: загрузка каталога при запуске

        tvGoal = findViewById(R.id.tvGoal)
        updateGoalText()

        adapter = DishAdapter(
            catalog.dishes,
            onClick = { position -> openDish(position) },
            onDelete = { position ->
                catalog.removeAt(position)
                adapter.notifyItemRemoved(position)
                persist()
            }
        )

        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)
        recyclerView.layoutManager = GridLayoutManager(this, 3)
        recyclerView.adapter = adapter

        findViewById<Button>(R.id.btnAdd).setOnClickListener { showDishDialog(null) }
        findViewById<Button>(R.id.btnGoal).setOnClickListener { showGoalDialog() }
        findViewById<Button>(R.id.btnDiary).setOnClickListener {
            startActivity(Intent(this, DiaryActivity::class.java))
        }

        val swipeCallback = object : ItemTouchHelper.SimpleCallback(
            0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT
        ) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ) = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.bindingAdapterPosition
                if (position == RecyclerView.NO_POSITION) return
                adapter.notifyItemChanged(position)
                showDishDialog(position)
            }
        }
        ItemTouchHelper(swipeCallback).attachToRecyclerView(recyclerView)

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)
        bottomNav.selectedItemId = R.id.nav_catalog
        bottomNav.setOnItemSelectedListener { item ->
            if (item.itemId == R.id.nav_about) {
                startActivity(Intent(this, AboutActivity::class.java))
                false
            } else {
                true
            }
        }
    }

    private fun persist() {
        csv.saveAll(catalog.dishes)
    }

    private fun updateGoalText() {
        tvGoal.text = "Дневная норма: ${prefs.readCalorieGoal()} ккал"
    }

    private fun openDish(position: Int) {
        val dish = catalog.get(position) ?: return
        val intent = Intent(this, DetailActivity::class.java)
            .putExtra("index", position)
            .putExtra("name", dish.name)
            .putExtra("calories", dish.calories)
            .putExtra("ingredients", dish.ingredients)
            .putExtra("description", dish.description)
            .putExtra("note", dish.note)
        detailLauncher.launch(intent)
    }

    private fun showGoalDialog() {
        val input = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_NUMBER
            hint = "Пусто — сбросить на ${PrefsStorage.DEFAULT_GOAL}"
        }
        AlertDialog.Builder(this)
            .setTitle("Дневная норма, ккал")
            .setView(input)
            .setPositiveButton("Сохранить") { _, _ ->
                val text = input.text.toString().trim()
                if (text.isEmpty()) {
                    prefs.clearCalorieGoal()
                } else {
                    val goal = text.toIntOrNull()
                    if (goal == null || goal <= 0) {
                        Toast.makeText(this, "Введите целое число больше 0", Toast.LENGTH_SHORT).show()
                        return@setPositiveButton
                    }
                    prefs.saveCalorieGoal(goal)
                }
                updateGoalText()
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun showDishDialog(position: Int?) {
        val view = layoutInflater.inflate(R.layout.dialog_dish, null)
        val etName = view.findViewById<EditText>(R.id.etName)
        val etCalories = view.findViewById<EditText>(R.id.etCalories)
        val etIngredients = view.findViewById<EditText>(R.id.etIngredients)
        val etDescription = view.findViewById<EditText>(R.id.etDescription)

        if (position != null) {
            val dish = catalog.dishes[position]
            etName.setText(dish.name)
            etCalories.setText(dish.calories.toString())
            etIngredients.setText(dish.ingredients)
            etDescription.setText(dish.description)
        }

        AlertDialog.Builder(this)
            .setTitle(if (position == null) "Новое блюдо" else "Редактирование блюда")
            .setView(view)
            .setPositiveButton("Сохранить") { _, _ ->
                val name = etName.text.toString()
                val calories = etCalories.text.toString()
                val ingredients = etIngredients.text.toString()
                val description = etDescription.text.toString()

                val ok = if (position == null) {
                    catalog.add(name, calories, ingredients, description)
                        .also { if (it) adapter.notifyItemInserted(catalog.dishes.size - 1) }
                } else {
                    catalog.update(position, name, calories, ingredients, description)
                        .also { if (it) adapter.notifyItemChanged(position) }
                }
                if (ok) {
                    persist()
                } else {
                    Toast.makeText(this, "Введите название и целую калорийность ≥ 0", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }
}