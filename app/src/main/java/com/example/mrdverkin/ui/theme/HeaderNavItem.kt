package com.example.mrdverkin.ui.theme

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.rememberNavController
import com.example.mrdverkin.BuildConfig

data class HeaderNavItem(
    val label: String,
    val route: String,
    val onClick: (() -> Unit)? = null
)


@Preview(showBackground = true)
@Composable
fun PreviewHeader() {
    val navController = rememberNavController()
    val navItems = listOf(
        HeaderNavItem("Создать заказ", "create_order_screen"),
        HeaderNavItem("Список заказов", "list_orders_seller_screen")
    )
    Header(navController = navController, navItems = navItems)
}
private val baseUrl = BuildConfig.BASE_URL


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

    val fontSizeSp = when {
        screenWidthDp <= 360 -> 12.sp     // маленькие экраны
        screenWidthDp <= 480 -> 14.sp     // средние экраны
        screenWidthDp <= 720 -> 16.sp     // телефоны с FullHD и меньше
        else -> 18.sp                    // планшеты и большие экраны
    }

    // Добавляем кнопку "Выход" в список навигации с кастомным onClick
    val itemsWithExit = navItems + HeaderNavItem(
        label = "Выход",
        route = "",
        onClick = {
            coroutineScope.launch {
                try {
                    val prefs = context.getSharedPreferences("session", Context.MODE_PRIVATE)
                    val sessionId = prefs.getString("JSESSIONID", null)

                    if (sessionId == null) {
                        Toast.makeText(context, "Сессия не найдена", Toast.LENGTH_SHORT).show()
                        return@launch
                    }

                    val client = OkHttpClient()
                    val request = Request.Builder()
                        .url("${baseUrl}logout")
                        .addHeader("Cookie", "JSESSIONID=$sessionId")
                        .get()
                        .build()

                    val response = withContext(Dispatchers.IO) {
                        client.newCall(request).execute()
                    }

                    if (response.isSuccessful) {
                        prefs.edit().remove("JSESSIONID").apply()
                        navController.navigate("login_screen")
                    } else {
                        Toast.makeText(context, "Ошибка выхода: ${response.code}", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(context, "Ошибка: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                }
            }
        }
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(130.dp)
            .background(color = Color(0xFF4E3629))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Row(
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .wrapContentWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            itemsWithExit.forEach { item ->
                Text(
                    text = item.label,
                    color = Color(0xFFE9D6C7),
                    fontSize = fontSizeSp, // Используем адаптивный размер
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clickable {
                            item.onClick?.invoke() ?: navController.navigate(item.route)
                        }
                        .padding(vertical = 8.dp)
                        .widthIn(min = 80.dp, max = 200.dp)
                        .wrapContentWidth()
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
