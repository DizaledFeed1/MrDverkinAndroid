package com.example.mrdverkin.ui.theme

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.platform.LocalConfiguration


data class HeaderNavItem(
    val label: String,
    val route: String
)

@Composable
fun Header(
    navController: NavController,
    navItems: List<HeaderNavItem>
) {
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    // Получаем ширину экрана в dp
    val configuration = LocalConfiguration.current
    val screenWidthDp = configuration.screenWidthDp

    // Количество кнопок (navItems + кнопка "Выход")
    val buttonsCount = navItems.size + 1


    // Выделяем примерный отступ между кнопками, чтобы равномерно распределить их на экране
    // Допустим, занимаем 80% ширины под кнопки, остальное - отступы
    val totalButtonsWidthDp = buttonsCount * 120 // грубо 80dp ширина каждой кнопки
    val freeSpaceDp = (screenWidthDp - totalButtonsWidthDp).coerceAtLeast(0)

    // Отступ между кнопками
    val spacingDp = if (buttonsCount > 1) freeSpaceDp / (buttonsCount - 1) else 0

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(130.dp)
            .background(color = Color(0xFF4E3629))
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Bottom
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                navItems.forEachIndexed { index, item ->
                    Text(
                        text = item.label,
                        color = Color(0xFFE9D6C7),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clickable {
                                navController.navigate(item.route)
                            }
                            .padding(vertical = 1.dp)
                            .width(120.dp) // фиксируем ширину для расчёта
                    )
                    if (index != navItems.lastIndex) {
                        Spacer(modifier = Modifier.width(spacingDp.dp))
                    }
                }

                Spacer(modifier = Modifier.width(spacingDp.dp))

                Text(
                    text = "Выход",
                    color = Color(0xFFE9D6C7),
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
                                            .url("https://fast-door.ru/api/logout")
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

@Composable
fun HeaderDown(color: Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(130.dp)
            .background(color = color)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    )
}
