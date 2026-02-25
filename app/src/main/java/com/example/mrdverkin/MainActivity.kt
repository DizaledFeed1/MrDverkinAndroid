package com.example.mrdverkin

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.mrdverkin.ui.theme.MrDverkinTheme
import com.google.firebase.analytics.ktx.analytics
import com.google.firebase.ktx.Firebase
import com.google.firebase.messaging.FirebaseMessaging

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Инициализация Firebase Analytics
        val analytics = Firebase.analytics
        val params = Bundle().apply {
            putString("test_param", "hello_from_app")
        }
        analytics.logEvent("test_event", params)
        Log.d("Firebase", "Logged test_event with params")

        enableEdgeToEdge()

        // Получение FCM-токена
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (!task.isSuccessful) {
                Log.w("FCM", "Не удалось получить токен", task.exception)
                return@addOnCompleteListener
            }
            val token = task.result
            Log.d("FCM", "Токен: $token")
            sendTokenToServer(token)
        }

        setContent {
            MrDverkinTheme {
                AppNavigation()
            }
        }
    }

    private fun sendTokenToServer(token: String) {
        // TODO: отправка на сервер
    }
}