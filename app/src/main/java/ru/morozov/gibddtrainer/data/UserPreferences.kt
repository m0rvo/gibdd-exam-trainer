package ru.morozov.gibddtrainer.data

import android.content.Context

class UserPreferences(context: Context) {
    private val prefs = context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)

    var userName: String
        get() = prefs.getString("user_name", "Гость") ?: "Гость"
        set(value) = prefs.edit().putString("user_name", value).apply()

    var plannedExamDate: Long
        get() = prefs.getLong("exam_date", 0L)
        set(value) = prefs.edit().putLong("exam_date", value).apply()
}