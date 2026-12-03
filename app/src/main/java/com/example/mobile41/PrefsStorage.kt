package com.example.mobile41

import android.content.Context

class PrefsStorage(context: Context) {

    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    fun readCalorieGoal(): Int = prefs.getInt(KEY_GOAL, DEFAULT_GOAL)

    fun saveCalorieGoal(goal: Int) {
        prefs.edit().putInt(KEY_GOAL, goal).apply()
    }

    fun clearCalorieGoal() {
        prefs.edit().remove(KEY_GOAL).apply()
    }

    companion object {
        private const val KEY_GOAL = "calorie_goal"
        const val DEFAULT_GOAL = 2000
    }
}