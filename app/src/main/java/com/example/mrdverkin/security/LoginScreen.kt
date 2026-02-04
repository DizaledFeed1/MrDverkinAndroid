package com.example.mrdverkin.security

import android.annotation.SuppressLint
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException

private val backgroundColor = Color(0xFFE9E9E9)
private val windowColor = Color(0xFF8B6649)
private val columnColor = Color(0xFFE8E7E7)
private val txtColor = Color(0xFFE7E6E6)
private val rectangleCollor = Color(0xFFE0E5EC)
private val buttonColor = Color(0xFF4E3629)

@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
fun LoginScreen(navController: NavController) {
    val context = LocalContext.current
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            val maxFormWidth = 400.dp
            val formWidth = if (maxWidth < maxFormWidth) maxWidth else maxFormWidth

            // Адаптивный размер шрифта для заголовка
            val titleFontSize = (formWidth.value * 0.12f).coerceIn(18f, 32f).sp

            Box(
                modifier = Modifier
                    .width(formWidth)
                    .background(windowColor, shape = MaterialTheme.shapes.medium)
                    .padding(24.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .fillMaxWidth(),
                ) {
                    Text(
                        text = "Вход",
                        fontSize = titleFontSize,
                        color = txtColor,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it },
                        label = { Text("Логин") },
                        modifier = Modifier
                            .background(columnColor)
                            .fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Пароль") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            CoroutineScope(Dispatchers.IO).launch {
                                sendLoginRequest(context, username, password, navController)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = buttonColor)
                    ) {
                        Text(
                            text = "Войти",
                            color = Color.White,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewLoginScreen() {
    val navController = rememberNavController()
    LoginScreen(navController = navController)
}

fun sendLoginRequest(context: Context, username: String, password: String, navController: NavController) {
    val json = JSONObject()
    json.put("username", username)
    json.put("password", password)

    val requestBody = json.toString()
        .toRequestBody("application/json; charset=utf-8".toMediaType())

    val request = Request.Builder()
        .url("https://fast-door.ru/api/login")
        .post(requestBody)
        .build()

    NetworkClient.client.newCall(request).enqueue(object : Callback {
        override fun onFailure(call: Call, e: IOException) {
            CoroutineScope(Dispatchers.Main).launch {
                print(e.message)
                Toast.makeText(context, "Ошибка сети: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }

        override fun onResponse(call: Call, response: Response) {
            CoroutineScope(Dispatchers.Main).launch {
                if (response.isSuccessful) {
                    // Извлекаем JSESSIONID из Set-Cookie
                    val cookies = response.headers("Set-Cookie")
                    var role: String? = null
                    for (cookie in cookies) {
                        if (cookie.startsWith("JSESSIONID")) {
                            val sessionId = cookie.substringAfter("JSESSIONID=").substringBefore(";")
                            // Сохраняем в SharedPreferences
                            val prefs = context.getSharedPreferences("session", Context.MODE_PRIVATE)
                            prefs.edit().putString("JSESSIONID", sessionId).apply()
                        }
                    }

                    // Получаем роль пользователя из тела ответа (предположим, что роль возвращается в JSON)
                    val responseBody = response.body?.string()
                    val jsonResponse = JSONObject(responseBody)
                    role = jsonResponse.getString("roles")

                    // Сохраняем роль в SharedPreferences
                    val sharedPref = context.getSharedPreferences("auth", Context.MODE_PRIVATE)
                    sharedPref.edit().putBoolean("isLoggedIn", true).apply() // Флаг авторизации
                    sharedPref.edit().putString("role", role).apply() // Сохраняем роль

                    // Переходим на главный экран в зависимости от роли
                    if (role == "salespeople") {
                        navController.navigate("seller_home")
                    } else if (role == "administrator") {
                        navController.navigate("admin_home")
                    } else if (role == "main") {
                        navController.navigate("main_installer_home")
                    } else {
                        // Для других ролей можно добавить другие экраны
                        navController.navigate("other_home")
                    }
                } else {
                    Toast.makeText(context, "Ошибка входа: ${response.code}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    })
}