package com.example.mrdverkin.admin

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.mrdverkin.dto.OrderItem
import com.example.mrdverkin.security.NetworkClient
import com.example.mrdverkin.ui.theme.Header
import com.example.mrdverkin.ui.theme.HeaderNavItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.Request
import org.json.JSONObject

private val brownHeader = Color(0xFF4E3629)
private val backgroundCollor = Color(0xFFE9D6C7)
private val brownTransparent = brownHeader.copy(alpha = 0.6f)


@Preview(showBackground = true)
@Composable
fun AdminHomePreview() {
    val navController = rememberNavController()
    AdminHome(navController)
}

// Функция загрузки заказов
fun loadOrders(context: Context, page: Int, onSuccess: (List<OrderItem>, Int) -> Unit) {
    val prefs = context.getSharedPreferences("session", Context.MODE_PRIVATE)
    val sessionId = prefs.getString("JSESSIONID", null)
    CoroutineScope(Dispatchers.IO).launch {
        try {
            val request = Request.Builder()
                .url("https://fast-door.ru/api/list/adminList?page=$page&size=10")
                .addHeader("Cookie", "JSESSIONID=$sessionId")
                .get()
                .build()
            val response = NetworkClient.client.newCall(request).execute()
            val body = response.body?.string() ?: ""
            if (response.isSuccessful) {
                val json = JSONObject(body)
                val arr = json.getJSONArray("orders")
                val list = mutableListOf<OrderItem>()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    list += OrderItem(
                        id = o.getInt("id"),
                        fullName = o.getString("fullName"),
                        address = o.getString("address"),
                        phone = o.getString("phone"),
                        dateOrder = o.optString("dateOrder", null),
                        frontDoorQuantity = o.getInt("frontDoorQuantity"),
                        inDoorQuantity = o.getInt("inDoorQuantity"),
                        installerName = o.optString("installerName", null),
                        messageSeller = o.getString("messageSeller"),
                        nickname = o.getString("nickname")
                    )
                }
                val totalPagesFromServer = json.getInt("totalPages")
                withContext(Dispatchers.Main) {
                    onSuccess(list, totalPagesFromServer)
                }
            } else {
                // можно показать Toast
                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        context,
                        "Ошибка загрузки: ${response.code}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        } catch (e: Exception) {
            withContext(Dispatchers.Main) {
                Toast.makeText(context, "Сеть: ${e.localizedMessage}", Toast.LENGTH_LONG)
                    .show()
            }
        }
    }
}

@Composable
fun AdminHome(navController: NavController) {
    var orders by remember { mutableStateOf<List<OrderItem>>(emptyList()) }
    var page by remember { mutableStateOf(0) }
    var totalPages by remember { mutableStateOf(1) } // по умолчанию 1
    var searchText by remember { mutableStateOf("") }
    val context = LocalContext.current

    val adminNavItems = emptyList<HeaderNavItem>()

    // Загрузка при старте
    LaunchedEffect(page) {
        loadOrders(context, page) { loadedOrders, pages ->
            orders = loadedOrders
            totalPages = pages
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Header(navController = navController, navItems = adminNavItems)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(backgroundCollor),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Список всех заказов",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(35.dp)
                    .padding(start = 25.dp)
                    .wrapContentHeight(Alignment.CenterVertically),
                style = TextStyle(
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = brownHeader,
                    textAlign = TextAlign.Start
                )
            )

            // Строка для ввода Ника продавца и кнопки
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Поле для ввода Ника продавца
                TextField(
                    value = searchText,
                    onValueChange = { searchText = it },
                    label = { Text("Поиск по магазину") },
                    modifier = Modifier
                        .weight(1f),
                    textStyle = TextStyle(fontSize = 16.sp)
                )

                // Кнопка для поиска или сортировки заказов
                Button(
                    onClick = {
                        if (searchText.isNotEmpty()) {
                            // Вставьте здесь вызов API или фильтрацию по нику
                            sortOrdersByNickname(context, searchText, page) { loadedOrders, pages ->
                                orders = loadedOrders
                                totalPages = pages
                            }
                        }
                    },
                    modifier = Modifier.padding(start = 16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = brownHeader)
                ) {
                    Text("Искать", color = Color.White)
                }
            }

            Box(modifier = Modifier.weight(1f)) {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(orders) { order ->
                        OrderCard(
                            order = order
                        )
                    }
                }
            }

            // 🔘 Кнопки для смены страницы
            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Button(
                    onClick = {
                        if (page > 0) page--
                    },
                    enabled = page > 0,
                    colors = ButtonDefaults.buttonColors(containerColor = brownHeader)
                ) {
                    Text("← Назад", color = Color.White)
                }

                Button(
                    onClick = { if (page < totalPages - 1) page++ },
                    enabled = page < totalPages - 1,
                    colors = ButtonDefaults.buttonColors(containerColor = brownHeader)
                ) {
                    Text("Вперёд →", color = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun OrderCard(
    order: OrderItem
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .background(Color(0xFFE0E5EC), RoundedCornerShape(10.dp))
    ) {
        Column(modifier = Modifier.padding(bottom = 60.dp)) {
            // Заголовок
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(70.dp)
                    .background(Color(0xFF4E3629), RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = order.address,
                    fontSize = 16.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }

            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                InfoRow("ФИО", order.fullName)
                InfoRow("Адрес", order.address)
                InfoRow("Номер", order.phone)
                InfoRow("Дата", order.dateOrder.toString())
                InfoRow("Входные двери", "${order.frontDoorQuantity} шт")
                InfoRow("Межкомнатные двери", "${order.inDoorQuantity} шт")
                InfoRow("Установщик", order.installerName ?: "—")
                InfoRow("Магазин", order!!.nickname!!)

                Spacer(modifier = Modifier.height(8.dp))

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Комментарий продавца",
                        fontWeight = FontWeight.Bold,
                        color = brownTransparent,
                        fontSize = 16.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        order.messageSeller,
                        fontSize = 16.sp,
                        color = brownHeader,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp)
                    )
                }
            }
        }
        // Кнопки прижаты к низу
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(60.dp),
            horizontalArrangement = Arrangement.spacedBy(1.dp) // расстояние между кнопками
        ) {
        }
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = brownTransparent,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            color = brownHeader,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .weight(1f)
                .padding(start = 12.dp),
            textAlign = TextAlign.Start
        )
    }
}

fun sortOrdersByNickname(context: Context, nickname: String, page: Int, onSuccess: (List<OrderItem>, Int) -> Unit) {
    val prefs = context.getSharedPreferences("session", Context.MODE_PRIVATE)
    val sessionId = prefs.getString("JSESSIONID", null)
    CoroutineScope(Dispatchers.IO).launch {
        try {
            val request = Request.Builder()
                .url("https://fast-door.ru/api/list/sort?nickname=$nickname&page=$page&size=10")
                .addHeader("Cookie", "JSESSIONID=$sessionId")
                .get()
                .build()
            val response = NetworkClient.client.newCall(request).execute()
            val body = response.body?.string() ?: ""
            if (response.isSuccessful) {
                val json = JSONObject(body)
                val arr = json.getJSONArray("orders")
                val list = mutableListOf<OrderItem>()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    list += OrderItem(
                        id = o.getInt("id"),
                        fullName = o.getString("fullName"),
                        address = o.getString("address"),
                        phone = o.getString("phone"),
                        dateOrder = o.optString("dateOrder", null),
                        frontDoorQuantity = o.getInt("frontDoorQuantity"),
                        inDoorQuantity = o.getInt("inDoorQuantity"),
                        installerName = o.optString("installerName"),
                        messageSeller = o.getString("messageSeller"),
                        nickname = o.getString("nickname")
                    )
                }
                val totalPagesFromServer = json.getInt("totalPages")
                withContext(Dispatchers.Main) {
                    onSuccess(list, totalPagesFromServer)
                }
            } else {
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Ошибка поиска: ${response.code}", Toast.LENGTH_LONG).show()
                }
            }
        } catch (e: Exception) {
            withContext(Dispatchers.Main) {
                Toast.makeText(context, "Сеть: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }
    }
}
