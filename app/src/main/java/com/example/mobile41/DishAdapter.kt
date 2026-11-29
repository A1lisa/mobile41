package com.example.mobile41

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class DishAdapter(
    private val dishes: List<Dish>,
    private val onClick: (Int) -> Unit,
    private val onDelete: (Int) -> Unit
) : RecyclerView.Adapter<DishAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvName)
        val tvCalories: TextView = view.findViewById(R.id.tvCalories)
        val tvIngredients: TextView = view.findViewById(R.id.tvIngredients)
        val tvDescription: TextView = view.findViewById(R.id.tvDescription)
        val tvNote: TextView = view.findViewById(R.id.tvNote)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_dish, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount() = dishes.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val dish = dishes[position]
        holder.tvName.text = dish.name
        holder.tvCalories.text = "${dish.calories} ккал/100 г"
        holder.tvIngredients.text = "Состав: ${dish.ingredients.ifEmpty { "—" }}"
        holder.tvDescription.text = "Описание: ${dish.description.ifEmpty { "—" }}"
        holder.tvNote.text = "Заметка: ${dish.note}"
        holder.tvNote.visibility = if (dish.note.isEmpty()) View.GONE else View.VISIBLE

        holder.itemView.setOnClickListener {
            val pos = holder.bindingAdapterPosition
            if (pos != RecyclerView.NO_POSITION) onClick(pos)
        }

        holder.itemView.setOnCreateContextMenuListener { menu, _, _ ->
            menu.add("Удалить").setOnMenuItemClickListener {
                val pos = holder.bindingAdapterPosition
                if (pos != RecyclerView.NO_POSITION) onDelete(pos)
                false
            }
        }
    }

}