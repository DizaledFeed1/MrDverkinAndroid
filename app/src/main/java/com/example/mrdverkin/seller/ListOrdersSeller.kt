//package com.example.mrdverkin.seller
//
//import android.content.Context
//import android.widget.Toast
//import androidx.compose.foundation.lazy.items
//import androidx.compose.foundation.background
//import androidx.compose.foundation.layout.Arrangement
//import androidx.compose.foundation.layout.Box
//import androidx.compose.foundation.layout.Column
//import androidx.compose.foundation.layout.Row
//import androidx.compose.foundation.layout.Spacer
//import androidx.compose.foundation.layout.fillMaxHeight
//import androidx.compose.foundation.layout.fillMaxSize
//import androidx.compose.foundation.layout.fillMaxWidth
//import androidx.compose.foundation.layout.height
//import androidx.compose.foundation.layout.navigationBarsPadding
//import androidx.compose.foundation.layout.padding
//import androidx.compose.foundation.layout.wrapContentHeight
//import androidx.compose.foundation.lazy.LazyColumn
//import androidx.compose.foundation.shape.RoundedCornerShape
//import androidx.compose.material3.AlertDialog
//import androidx.compose.material3.Button
//import androidx.compose.material3.ButtonDefaults
//import androidx.compose.material3.Text
//import androidx.compose.material3.TextButton
//import androidx.compose.runtime.Composable
//import androidx.compose.runtime.LaunchedEffect
//import androidx.compose.runtime.getValue
//import androidx.compose.runtime.mutableStateOf
//import androidx.compose.runtime.remember
//import androidx.compose.runtime.rememberCoroutineScope
//import androidx.compose.runtime.setValue
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.platform.LocalContext
//import androidx.compose.ui.text.TextStyle
//import androidx.compose.ui.text.font.FontWeight
//import androidx.compose.ui.text.style.TextAlign
//import androidx.compose.ui.tooling.preview.Preview
//import androidx.compose.ui.unit.dp
//import androidx.compose.ui.unit.sp
//import androidx.navigation.NavController
//import androidx.navigation.compose.rememberNavController
//import com.example.mrdverkin.BuildConfig
//import com.example.mrdverkin.components.InfoRow
//import com.example.mrdverkin.dto.OrderItem
//import com.example.mrdverkin.security.NetworkClient
//import com.example.mrdverkin.ui.theme.Header
//import com.example.mrdverkin.ui.theme.HeaderNavItem
//import kotlinx.coroutines.CoroutineScope
//import kotlinx.coroutines.Dispatchers
//import kotlinx.coroutines.launch
//import kotlinx.coroutines.withContext
//import okhttp3.Request
//import org.json.JSONObject
//
//private val brownHeader = Color(0xFF4E3629)
//private val backgroundCollor = Color(0xFFE9D6C7)
//private val brownTransparent = brownHeader.copy(alpha = 0.6f)
//private val baseUrl = BuildConfig.BASE_URL
//
//
//@Preview(showBackground = true)
//@Composable
//fun OrdersListScreenPreview() {
//    val navController = rememberNavController()
//    OrdersListScreen(navController)
//}
//
//// Функция загрузки заказов
//fun loadOrders(context: Context, page: Int, onSuccess: (List<OrderItem>, Int) -> Unit) {
//    val prefs = context.getSharedPreferences("session", Context.MODE_PRIVATE)
//    val sessionId = prefs.getString("JSESSIONID", null)
//    CoroutineScope(Dispatchers.IO).launch {
//        try {
//            val request = Request.Builder()
//                .url("${baseUrl}list/sellerList?page=$page&size=10")
//                .addHeader("Cookie", "JSESSIONID=$sessionId")
//                .get()
//                .build()
//            val response = NetworkClient.client.newCall(request).execute()
//            val body = response.body?.string() ?: ""
//            if (response.isSuccessful) {
//                val json = JSONObject(body)
//                val arr = json.getJSONArray("orders")
//                val list = mutableListOf<OrderItem>()
//                for (i in 0 until arr.length()) {
//                    val o = arr.getJSONObject(i)
//                    list += OrderItem(
//                        id = o.getInt("id"),
//                        fullName = o.getString("fullName"),
//                        address = o.getString("address"),
//                        phone = o.getString("phone"),
//                        dateOrder = o.optString("dateOrder", null),
//                        frontDoorQuantity = o.getInt("frontDoorQuantity"),
//                        inDoorQuantity = o.getInt("inDoorQuantity"),
//                        installerName = o.optString("installerName", null),
//                        messageSeller = o.getString("messageSeller"),
//                        nickname = o.getString("nickname")
//                    )
//                }
//                val totalPagesFromServer = json.getInt("totalPages")
//                withContext(Dispatchers.Main) {
//                    onSuccess(list, totalPagesFromServer)
//                }
//            } else {
//                // можно показать Toast
//                withContext(Dispatchers.Main) {
//                    Toast.makeText(
//                        context,
//                        "Ошибка загрузки: ${response.code}",
//                        Toast.LENGTH_LONG
//                    ).show()
//                }
//            }
//        } catch (e: Exception) {
//            withContext(Dispatchers.Main) {
//                Toast.makeText(context, "Сеть: ${e.localizedMessage}", Toast.LENGTH_LONG)
//                    .show()
//            }
//        }
//    }
//}
//
//@Composable
//fun OrdersListScreen(navController: NavController) {
//    val listOrderItem = listOf(
//        HeaderNavItem("Главная", "seller_home"),
//        HeaderNavItem("Создать заказ", "create_order_screen")
//    )
//    var orders by remember { mutableStateOf<List<OrderItem>>(emptyList()) }
//    var page by remember { mutableStateOf(0) }
//    var totalPages by remember { mutableStateOf(1) } // по умолчанию 1
//    val context = LocalContext.current
//
//
//    // Загрузка при старте
//    LaunchedEffect(page) {
//        loadOrders(context, page) { loadedOrders, pages ->
//            orders = loadedOrders
//            totalPages = pages
//        }
//    }
//
//    Column(modifier = Modifier.fillMaxSize()) {
//        Header(navController = navController, navItems = listOrderItem)
//        Column(
//            modifier = Modifier
//                .weight(1f)
//                .fillMaxWidth()
//                .navigationBarsPadding()
//                .background(backgroundCollor),
//            horizontalAlignment = Alignment.CenterHorizontally
//        ) {
//            Text(
//                text = "Список всех заказов",
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .height(35.dp)
//                    .padding(start = 25.dp)
//                    .wrapContentHeight(Alignment.CenterVertically),
//                style = TextStyle(
//                    fontSize = 20.sp,
//                    fontWeight = FontWeight.Bold,
//                    color = brownHeader,
//                    textAlign = TextAlign.Start
//                )
//            )
//
//            Box(modifier = Modifier.weight(1f)) {
//                LazyColumn(
//                    verticalArrangement = Arrangement.spacedBy(12.dp),
//                    modifier = Modifier.fillMaxSize()
//                ) {
//                    items(orders) { order ->
//                        OrderCard(
//                            order = order,
//                            onEdit = {  orderId ->
//                                // Переход на экран редактирования заказа, передавая заказ
//                                navController.navigate("edit_order/${order.id}") },
//                            onDelete = { orderId ->
//                                loadOrders(context, page) { loadedOrders, pages ->
//                                    orders = loadedOrders
//                                    totalPages = pages
//                                }
//                            }
//                        )
//                    }
//                }
//            }
//// 🔘 Кнопки для смены страницы
//            Spacer(modifier = Modifier.height(16.dp))
//
//            Row(
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .navigationBarsPadding()
//                    .padding(horizontal = 16.dp),
//                horizontalArrangement = Arrangement.SpaceBetween
//            ) {
//                Button(
//                    onClick = {
//                        if (page > 0) page--
//                    },
//                    enabled = page > 0,
//                    colors = ButtonDefaults.buttonColors(containerColor = brownHeader)
//                ) {
//                    Text("← Назад", color = Color.White)
//                }
//
//                Button(
//                    onClick = { if (page < totalPages - 1) page++ },
//                    enabled = page < totalPages - 1,
//                    colors = ButtonDefaults.buttonColors(containerColor = brownHeader)
//                ) {
//                    Text("Вперёд →", color = Color.White)
//                }
//            }
//
//            Spacer(modifier = Modifier.height(16.dp))
//        }
//    }
//}
//
//@Composable
//fun OrderCard(
//    order: OrderItem,
//    onEdit: (Int) -> Unit,
//    onDelete: (Int) -> Unit
//) {
//    val context = LocalContext.current
//    val scope = rememberCoroutineScope()
//    var showConfirmDialog by remember { mutableStateOf(false) }
//
//    Box(
//        modifier = Modifier
//            .fillMaxWidth()
//            .padding(horizontal = 16.dp)
//            .background(Color(0xFFE0E5EC), RoundedCornerShape(10.dp))
//    ) {
//        Column(modifier = Modifier.padding(bottom = 60.dp)) {
//            // Заголовок
//            Box(
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .height(70.dp)
//                    .background(Color(0xFF4E3629), RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp)),
//                contentAlignment = Alignment.Center
//            ) {
//                Text(
//                    text = order.address,
//                    fontSize = 16.sp,
//                    color = Color.White,
//                    fontWeight = FontWeight.Bold
//                )
//            }
//            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
//                InfoRow("ФИО", order.fullName)
//                InfoRow("Номер", order.phone)
//                InfoRow("Дата", order.dateOrder.toString())
//                InfoRow("Входные двери", "${order.frontDoorQuantity} шт")
//                InfoRow("Межкомнатные двери", "${order.inDoorQuantity} шт")
//                InfoRow("Установщик", order.installerName ?: "—")
//
//                Spacer(modifier = Modifier.height(8.dp))
//
//                Column(
//                    modifier = Modifier.fillMaxWidth(),
//                    horizontalAlignment = Alignment.CenterHorizontally
//                ) {
//                    Text(
//                        text = "Ваш комментарий",
//                        fontWeight = FontWeight.Bold,
//                        color = brownTransparent,
//                        fontSize = 16.sp,
//                        textAlign = TextAlign.Center,
//                        modifier = Modifier.fillMaxWidth()
//                    )
//                    Text(
//                        order.messageSeller,
//                        fontSize = 16.sp,
//                        color = brownHeader,
//                        fontWeight = FontWeight.Bold,
//                        textAlign = TextAlign.Center,
//                        modifier = Modifier
//                            .fillMaxWidth()
//                            .padding(top = 4.dp)
//                    )
//                }
//            }
//        }
//        // Кнопки прижаты к низу
//        Row(
//            modifier = Modifier
//                .align(Alignment.BottomCenter)
//                .fillMaxWidth()
//                .height(60.dp),
//            horizontalArrangement = Arrangement.spacedBy(1.dp) // расстояние между кнопками
//        ) {
//            Button(
//                onClick = { onEdit(order.id) },
//                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4E3629)),
//                shape = RoundedCornerShape(bottomStart = 0.dp),
//                modifier = Modifier
//                    .weight(1f)
//                    .fillMaxHeight()
//            ) {
//                Text("Изменить", color = Color.White)
//            }
//
//            if (showConfirmDialog) {
//                AlertDialog(
//                    onDismissRequest = { showConfirmDialog = false },
//                    title = { Text("Подтверждение удаления") },
//                    text = { Text("Вы уверены, что хотите удалить этот заказ?") },
//                    confirmButton = {
//                        TextButton(onClick = {
//                            showConfirmDialog = false
//                            scope.launch {
//                                deleteOrder(
//                                    context,
//                                    order.id,
//                                    onSuccess = {
//                                        onDelete(order.id)
//                                        Toast.makeText(context, "Заказ удалён", Toast.LENGTH_SHORT).show()
//                                    },
//                                    onError = { errorMessage ->
//                                        Toast.makeText(context, errorMessage, Toast.LENGTH_LONG).show()
//                                    }
//                                )
//                            }
//                        }) {
//                            Text("Удалить", color = Color.Red)
//                        }
//                    },
//                    dismissButton = {
//                        TextButton(onClick = { showConfirmDialog = false }) {
//                            Text("Отмена")
//                        }
//                    }
//                )
//            }
//
//            Button(
//                onClick = { showConfirmDialog = true },
//                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4E3629)),
//                shape = RoundedCornerShape(bottomEnd = 0.dp),
//                modifier = Modifier
//                    .weight(1f)
//                    .fillMaxHeight()
//            ) {
//                Text("Удалить", color = Color.White)
//            }
//        }
//    }
//}
//
//suspend fun deleteOrder(context: Context,orderId: Int, onSuccess: () -> Unit, onError: (String) -> Unit) {
//    val prefs = context.getSharedPreferences("session", Context.MODE_PRIVATE)
//    val sessionId = prefs.getString("JSESSIONID", null)
//    withContext(Dispatchers.IO) {
//        try {
//            val request = Request.Builder()
//                .url("${baseUrl}delete?id=$orderId")
//                .addHeader("Cookie", "JSESSIONID=$sessionId")
//                .delete()
//                .build()
//
//            val response = NetworkClient.client.newCall(request).execute()
//            if (response.isSuccessful) {
//                withContext(Dispatchers.Main) {
//                    onSuccess()
//                }
//            } else {
//                withContext(Dispatchers.Main) {
//                    onError("Ошибка удаления: ${response.code}")
//                }
//            }
//        } catch (e: Exception) {
//            withContext(Dispatchers.Main) {
//                onError("Ошибка сети: ${e.localizedMessage}")
//            }
//        }
//    }
//}