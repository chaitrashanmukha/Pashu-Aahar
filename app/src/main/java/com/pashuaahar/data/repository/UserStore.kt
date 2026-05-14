package com.pashuaahar.data.repository

import android.content.Context

class UserStore(context: Context) {
    private val preferences = context.getSharedPreferences("pashu_users", Context.MODE_PRIVATE)

    fun createAccount(username: String, contact: String, password: String): Boolean {
        val userKey = username.trim().lowercase()
        if (userKey.isBlank() || contact.isBlank() || password.length < 4) return false
        if (preferences.contains(passwordKey(userKey))) return false

        preferences.edit()
            .putString(passwordKey(userKey), password)
            .putString(contactKey(userKey), contact.trim())
            .apply()
        return true
    }

    fun login(username: String, password: String): Boolean {
        val userKey = username.trim().lowercase()
        return preferences.getString(passwordKey(userKey), null) == password
    }

    fun passwordHint(username: String): String? {
        val userKey = username.trim().lowercase()
        val contact = preferences.getString(contactKey(userKey), null) ?: return null
        return "Account found for $contact. Please use the password you created for this phone/email."
    }

    private fun passwordKey(username: String): String = "password_$username"

    private fun contactKey(username: String): String = "contact_$username"
}
