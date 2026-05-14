package com.pashuaahar.data.repository

import android.content.Context
import com.pashuaahar.data.model.Cow

class CowHistoryStore(context: Context) {
    private val preferences = context.getSharedPreferences("pashu_cow_history", Context.MODE_PRIVATE)

    fun saveCow(username: String, cow: Cow) {
        val key = historyKey(username)
        val record = listOf(
            cow.name,
            cow.breed.displayName,
            "${cow.weightKg} kg",
            "${cow.milkYieldLiters} L/day",
            cow.lactationStage.displayName
        ).joinToString(" | ")
        val existing = preferences.getStringSet(key, emptySet()).orEmpty().toMutableSet()
        existing.add(record)
        preferences.edit().putStringSet(key, existing).apply()
    }

    fun getCowCount(username: String): Int {
        return preferences.getStringSet(historyKey(username), emptySet()).orEmpty().size
    }

    fun getRecentCows(username: String): List<String> {
        return preferences.getStringSet(historyKey(username), emptySet()).orEmpty().toList().takeLast(3)
    }

    private fun historyKey(username: String): String = "history_${username.trim().lowercase()}"
}
