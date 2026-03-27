package com.example.mrdverkin.data

import android.content.Context

class SessionPrefs(context: Context) {
    private val prefs = context.getSharedPreferences("session", Context.MODE_PRIVATE)

    fun getSessionId(): String? = prefs.getString("JSESSIONID", null)

    fun saveSessionId(sessionId: String) {
        prefs.edit().putString("JSESSIONID", sessionId).apply()
    }

    fun clearSession() {
        prefs.edit().clear().apply()
    }
}