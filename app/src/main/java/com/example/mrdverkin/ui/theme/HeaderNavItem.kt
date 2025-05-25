package com.example.mrdverkin.ui.theme

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import androidx.compose.ui.graphics.Color


data class HeaderNavItem(
    val label: String,
    val route: String
)

@Composable
fun Header(
    navController: NavController,
    color: Color,
    navItems: List<HeaderNavItem>
) {
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(130.dp)
            .background(color = color)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Bottom
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                navItems.forEach { item ->
                    Text(
                        text = item.label,
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clickable {
                                navController.navigate(item.route)
                            }
                            .padding(1.dp)
                    )
                }

                // Захардкоженная кнопка "Выход"
                Text(
                    text = "Выход",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clickable {
                            coroutineScope.launch {
                                try {
                                    val prefs = context.getSharedPreferences("session", Context.MODE_PRIVATE)
                                    val sessionId = prefs.getString("JSESSIONID", null)

                                    if (sessionId == null) {
                                        withContext(Dispatchers.Main) {
                                            Toast.makeText(context, "Сессия не найдена", Toast.LENGTH_SHORT).show()
                                        }
                                        return@launch
                                    }

                                    withContext(Dispatchers.IO) {
                                        val client = OkHttpClient()
                                        val request = Request.Builder()
                                            .url("http://fast-door.ru/api/logout")
                                            .addHeader("Cookie", "JSESSIONID=$sessionId")
                                            .get()
                                            .build()

                                        val response = client.newCall(request).execute()

                                        if (response.isSuccessful) {
                                            prefs.edit().remove("JSESSIONID").apply()
                                            withContext(Dispatchers.Main) {
                                                navController.navigate("login_screen")
                                            }
                                        } else {
                                            withContext(Dispatchers.Main) {
                                                Toast.makeText(context, "Ошибка выхода: ${response.code}", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    }
                                } catch (e: Exception) {
                                    withContext(Dispatchers.Main) {
                                        Toast.makeText(context, "Ошибка: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                                    }
                                }
                            }
                        }
                        .padding(1.dp)
                )
            }
        }
    }
}
