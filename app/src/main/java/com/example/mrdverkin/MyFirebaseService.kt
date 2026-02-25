//package com.example.mrdverkin
//
//import com.google.firebase.messaging.FirebaseMessagingService
//import android.util.Log
//
//class MyFirebaseService : FirebaseMessagingService() {
//
//    override fun onNewToken(token: String) {
//        super.onNewToken(token)
//        Log.d("FCM", "Новый токен: $token")
//
//        // Отправь токен на свой сервер
//        sendTokenToServer(token)
//    }
//
//    private fun sendTokenToServer(token: String) {
//        // Тут твой код для отправки токена на Spring Boot сервер
//        // Например через Retrofit или Ktor client
//    }
//}