package com.example.fixmyfit
import android.content.Context
import android.content.SharedPreferences
class SessionManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    companion object {
        private const val PREF_NAME     = "FixMyFitSession"
        private const val KEY_IS_LOGIN  = "isLogin"
        private const val KEY_USERNAME  = "username"
        private const val KEY_NAME      = "name"
        private const val KEY_EMAIL     = "email"
        private const val KEY_PHONE     = "phone"
        private const val KEY_LOCATION  = "location"
    }

    fun saveLoginSession(username: String, name: String = "", email: String = "", phone: String = "", location: String = "Jakarta, Indonesia") {
        prefs.edit().apply {
            putBoolean(KEY_IS_LOGIN, true)
            putString(KEY_USERNAME, username)
            putString(KEY_NAME, name)
            putString(KEY_EMAIL, email)
            putString(KEY_PHONE, phone)
            putString(KEY_LOCATION, location)
            apply()
        }
    }

    fun isLoggedIn(): Boolean = prefs.getBoolean(KEY_IS_LOGIN, false)
    fun getUsername(): String = prefs.getString(KEY_USERNAME, "-") ?: "-"
    fun getNama(): String = prefs.getString(KEY_NAME, "User") ?: "User"
    fun getEmail(): String = prefs.getString(KEY_EMAIL, "-") ?: "-"
    fun getTelepon(): String = prefs.getString(KEY_PHONE, "-") ?: "-"
    fun getLokasi(): String = prefs.getString(KEY_LOCATION, "Jakarta, Indonesia") ?: "Jakarta, Indonesia"
    fun clearSession() {
        prefs.edit().clear().apply()
    }
}