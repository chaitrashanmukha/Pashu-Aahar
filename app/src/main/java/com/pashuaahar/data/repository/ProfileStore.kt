package com.pashuaahar.data.repository

import android.content.Context

class ProfileStore(context: Context) {
    private val preferences = context.getSharedPreferences("pashu_profiles", Context.MODE_PRIVATE)

    fun saveProfileImage(username: String, uri: String) {
        preferences.edit().putString(imageKey(username), uri).apply()
    }

    fun getProfileImage(username: String): String? {
        return preferences.getString(imageKey(username), null)
    }

    private fun imageKey(username: String): String = "image_${username.trim().lowercase()}"
}
