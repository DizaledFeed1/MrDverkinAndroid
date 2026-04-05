package com.example.mrdverkin.data

import android.content.Context
import com.example.mrdverkin.BuildConfig
import com.example.mrdverkin.security.ApiException
import com.example.mrdverkin.security.NetworkClient
import kotlinx.coroutines.suspendCancellableCoroutine
import okhttp3.Call
import android.util.Log
import okhttp3.Callback
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import org.json.JSONObject
import java.io.IOException

class AuthRepository(
    private val context: Context
) {

    private val baseUrl = BuildConfig.BASE_URL

    suspend fun login(username: String, password: String, rememberMe: Boolean): Result<String> =
        suspendCancellableCoroutine { cont ->

            val json = JSONObject().apply {
                put("username", username)
                put("password", password)
            }

            val requestBody = json.toString()
                .toRequestBody("application/json; charset=utf-8".toMediaType())

            val request = Request.Builder()
                .url("${baseUrl}login?remember-me=$rememberMe")
                .post(requestBody)
                .build()

            NetworkClient.client.newCall(request).enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    Log.e("AuthRepository", "Login FAILED", e)
                    Log.e("AuthRepository", "Exception type: ${e.javaClass.simpleName}")
                    Log.e("AuthRepository", "Exception message: ${e.message}")

                    cont.resume(Result.failure(e), null)
                }

                override fun onResponse(call: Call, response: Response) {
                    if (!response.isSuccessful) {
                        cont.resume(
                            Result.failure(ApiException(response.code)),
                            null
                        )
                        return
                    }

                    val body = response.body?.string()
                    val role = JSONObject(body).getString("roles")

                    val cookies = response.headers("Set-Cookie")
                    cookies.firstOrNull { it.startsWith("JSESSIONID") }?.let {
                        val sessionId = it.substringAfter("=").substringBefore(";")
                        context.getSharedPreferences("session", Context.MODE_PRIVATE)
                            .edit().putString("JSESSIONID", sessionId)
                            .putString("authority", role)
                            .apply()
                    }


                    context.getSharedPreferences("auth", Context.MODE_PRIVATE)
                        .edit()
                        .putBoolean("isLoggedIn", true)
                        .putString("role", role)
                        .apply()

                    cont.resume(Result.success(role), null)
                }
            })
        }

    suspend fun logout(): Result<Unit> = suspendCancellableCoroutine { cont ->

        val prefs = context.getSharedPreferences("session", Context.MODE_PRIVATE)
        val sessionId = prefs.getString("JSESSIONID", null)

        if (sessionId == null) {
            cont.resume(Result.success(Unit), null)
            return@suspendCancellableCoroutine
        }

        val request = Request.Builder()
            .url("${baseUrl}logout")
            .addHeader("Cookie", "JSESSIONID=$sessionId")
            .get()
            .build()

        NetworkClient.client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                cont.resume(Result.failure(e), null)
            }

            override fun onResponse(call: Call, response: Response) {
                // Очищаем сессию локально независимо от ответа сервера
                prefs.edit().remove("JSESSIONID").apply()
                context.getSharedPreferences("auth", Context.MODE_PRIVATE)
                    .edit()
                    .putBoolean("isLoggedIn", false)
                    .remove("role")
                    .apply()

                if (response.isSuccessful) {
                    cont.resume(Result.success(Unit), null)
                } else {
                    // Сервер вернул ошибку, но локально мы уже "вышли"
                    cont.resume(Result.failure(ApiException(response.code)), null)
                }
            }
        })

        // Обработка отмены корутины (например, при уходе с экрана)
        cont.invokeOnCancellation {
            // Можно добавить логирование, если нужно
        }
    }
}
