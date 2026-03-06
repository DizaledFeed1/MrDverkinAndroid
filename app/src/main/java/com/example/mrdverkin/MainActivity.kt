package com.example.mrdverkin

import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.mrdverkin.ui.theme.MrDverkinTheme
import com.google.firebase.analytics.ktx.analytics
import com.google.firebase.ktx.Firebase
import com.google.firebase.messaging.FirebaseMessaging
import android.Manifest

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this, Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    1001
                )
            }
        }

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
        Log.d("Имитация отправки токена на сервер", "")
        // TODO: отправка на сервер
    }
}