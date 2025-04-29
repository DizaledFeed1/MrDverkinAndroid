//package com.example.mrdverkin.seller
//
//import android.content.Context
//import android.widget.Toast
//import androidx.lifecycle.ViewModel
//import androidx.lifecycle.viewModelScope
//import kotlinx.coroutines.flow.MutableStateFlow
//import kotlinx.coroutines.flow.StateFlow
//import kotlinx.coroutines.launch
//import okhttp3.*
//import okhttp3.MediaType.Companion.toMediaType
//import okhttp3.RequestBody.Companion.toRequestBody
//import org.json.JSONObject
//import java.io.IOException
//
//class LoginViewModel : ViewModel() {
//    private val _isLoginSuccessful = MutableStateFlow(false)
//    val isLoginSuccessful: StateFlow<Boolean> = _isLoginSuccessful
//
//    var username = MutableStateFlow("")
//    var password = MutableStateFlow("")
//
//    fun login(context: Context, onLoginSuccess: () -> Unit) {
//        val client = OkHttpClient()
//
//        val json = JSONObject().apply {
//            put("username", username.value)
//            put("password", password.value)
//        }
//
//        val requestBody = json.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
//
//        val request = Request.Builder()
//            .url("http://fast-door.ru/api/login")
//            .post(requestBody)
//            .build()
//
//        client.newCall(request).enqueue(object : Callback {
//            override fun onFailure(call: Call, e: IOException) {
//                e.printStackTrace()
//                viewModelScope.launch {
//                    // Показать ошибку сети в UI потоке
//                    Toast.makeText(context, "Ошибка сети: ${e.message}", Toast.LENGTH_SHORT).show()
//                }
//            }
//
//            override fun onResponse(call: Call, response: Response) {
//                viewModelScope.launch {
//                    if (response.isSuccessful) {
//                        // Успешный вход
//                        _isLoginSuccessful.value = true
//                        Toast.makeText(context, "Вход успешен!", Toast.LENGTH_SHORT).show()
//                        onLoginSuccess() // Навигация из Composable
//                    } else {
//                        // Ошибка входа
//                        Toast.makeText(context, "Ошибка входа: ${response.code}", Toast.LENGTH_SHORT).show()
//                    }
//                }
//            }
//        })
//    }
//}
//
//
