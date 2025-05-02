package com.example.mrdverkin.seller

import android.widget.Toast
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.mrdverkin.dto.OrderItem
import com.example.mrdverkin.security.NetworkClient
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
fun OrdersListScreenPreview() {
    val sampleOrders = listOf("Заказ №1", "Заказ №2", "Заказ №3", "...") // данные подставляешь свои
//    OrdersListScreen(orders = sampleOrders)
}


@Composable
fun OrdersListScreen(navController: NavController) {

    // состояние для списка
    var orders by remember { mutableStateOf<List<OrderItem>>(emptyList()) }
    val context = LocalContext.current

    // при старте экрана подгружаем страницу 1 размера 10
    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            try {
                val request = Request.Builder()
                    .url("http://fast-door.ru/api/list/sellerList?page=0&size=10")
                    .get()
                    .build()
                val response = NetworkClient.client.newCall(request).execute()
                val body = response.body?.string() ?: ""
                if (response.isSuccessful) {
                    val json = JSONObject(body)
                    val pages = json.getInt("totalPages")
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
                            userName = o.getString("nickname")
                        )
                    }
                    withContext(Dispatchers.Main) {
                        orders = list
                    }
                } else {
                    // можно показать Toast
                    withContext(Dispatchers.Main) {
                        Toast.makeText(context, "Ошибка загрузки: ${response.code}", Toast.LENGTH_LONG).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Сеть: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Header(navController = navController, color = brownHeader, currentScreen = "list")
        Column(
            modifier = Modifier
                .weight(1f)                    // займёт всё свободное место
                .fillMaxWidth()
                .background(backgroundCollor), // фон — только этой части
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

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(orders) { order ->
                    OrderCard(
                        order = order,
                        onEdit = { orderId ->
                            // здесь будет логика редактирования, например:
                            Toast.makeText(context, "Редактировать заказ $orderId", Toast.LENGTH_SHORT).show()
                        },
                        onDelete = { orderId ->
                            // здесь будет логика удаления, например:
                            Toast.makeText(context, "Удалить заказ $orderId", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun OrderCard(
    order: OrderItem,
    onEdit: (Int) -> Unit,
    onDelete: (Int) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .width(400.dp)
            .background(Color(0xFFE0E5EC), RoundedCornerShape(10.dp))
//            .shadow(4.dp, RoundedCornerShape(10.dp))
    ) {
        Column(modifier = Modifier.padding(bottom = 60.dp)) {
            // Заголовок
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(70.dp)
//                    .padding(horizontal = 8.dp)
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
                InfoRow("Номер", order.phone)
                InfoRow("Дата", order.dateOrder.toString())
                InfoRow("Входные двери", "${order.frontDoorQuantity} шт")
                InfoRow("Межкомнатные двери", "${order.inDoorQuantity} шт")
                InfoRow("Установщик", order.installerName ?: "—")

                Spacer(modifier = Modifier.height(8.dp))

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Ваш комментарий",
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
            Button(
                onClick = { onEdit(order.id) },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4E3629)),
                shape = RoundedCornerShape(bottomStart = 0.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                Text("Изменить", color = Color.White)
            }

            Button(
                onClick = {
                    // Запускаем корутину для вызова suspend функции
                    scope.launch {
                        deleteOrder(
                            order.id,
                            onSuccess = {
//                                loadOrders()
                                Toast.makeText(context, "Заказ удалён", Toast.LENGTH_SHORT).show()
                            },
                            onError = { errorMessage ->
                                Toast.makeText(context, errorMessage, Toast.LENGTH_LONG).show()
                            }
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4E3629)),
                shape = RoundedCornerShape(bottomEnd = 0.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                Text("Удалить", color = Color.White)
            }
        }
    }
}

suspend fun deleteOrder(orderId: Int, onSuccess: () -> Unit, onError: (String) -> Unit) {
    withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder()
                .url("http://fast-door.ru/api/list/delete?id=$orderId") // или localhost, если локально
                .delete()
                .build()

            val response = NetworkClient.client.newCall(request).execute()
            if (response.isSuccessful) {
                withContext(Dispatchers.Main) {
                    onSuccess()
                }
            } else {
                withContext(Dispatchers.Main) {
                    onError("Ошибка удаления: ${response.code}")
                }
            }
        } catch (e: Exception) {
            withContext(Dispatchers.Main) {
                onError("Ошибка сети: ${e.localizedMessage}")
            }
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


