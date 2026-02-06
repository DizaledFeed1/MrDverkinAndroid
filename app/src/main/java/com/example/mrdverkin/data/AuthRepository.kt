package com.example.mrdverkin.data

import android.content.Context
import com.example.mrdverkin.security.ApiException
import com.example.mrdverkin.security.NetworkClient
import kotlinx.coroutines.suspendCancellableCoroutine
import okhttp3.Call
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

    suspend fun login(username: String, password: String, rememberMe: Boolean): Result<String> =
        suspendCancellableCoroutine { cont ->

            val json = JSONObject().apply {
                put("username", username)
                put("password", password)
            }

            val requestBody = json.toString()
                .toRequestBody("application/json; charset=utf-8".toMediaType())

            val request = Request.Builder()
                .url("https://fast-door.ru/api/login?remember-me=$rememberMe")
                .post(requestBody)
                .build()

            NetworkClient.client.newCall(request).enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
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

                    val cookies = response.headers("Set-Cookie")
                    cookies.firstOrNull { it.startsWith("JSESSIONID") }?.let {
                        val sessionId = it.substringAfter("=").substringBefore(";")
                        context.getSharedPreferences("session", Context.MODE_PRIVATE)
                            .edit().putString("JSESSIONID", sessionId).apply()
                    }

                    val body = response.body?.string()
                    val role = JSONObject(body).getString("roles")

                    context.getSharedPreferences("auth", Context.MODE_PRIVATE)
                        .edit()
                        .putBoolean("isLoggedIn", true)
                        .putString("role", role)
                        .apply()

                    cont.resume(Result.success(role), null)
                }
            })
        }
}
