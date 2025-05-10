package com.example.mrdverkin

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import androidx.compose.ui.tooling.preview.Preview
import com.example.mrdverkin.dto.AvailabilityDate
import com.example.mrdverkin.dto.CustomCalendar
import com.example.mrdverkin.dto.OrderItem
import com.example.mrdverkin.dto.RetrofitInstance
import com.example.mrdverkin.security.NetworkClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.Request
import org.json.JSONObject

private val backgroundCollor = Color(0xFFE9D6C7)
private val brownHeader = Color(0xFF4E3629)


@Composable
fun EditOrderScreen(navController: NavController, orderId: Int) {
    var order by remember { mutableStateOf<OrderItem?>(null) }
    var fullName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var dateOrder by remember { mutableStateOf("") }
    var frontDoorQuantity by remember { mutableIntStateOf(0) }
    var inDoorQuantity by remember { mutableIntStateOf(0) }
    var messageSeller by remember { mutableStateOf("") }
    var installerName by remember { mutableStateOf("") }
    var messageMainInstaller by remember { mutableStateOf("") }
    var isSeller by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    var showCalendar by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    var availability by remember { mutableStateOf<List<AvailabilityDate>>(emptyList()) }

    val context = LocalContext.current
    val prefs = context.getSharedPreferences("session", Context.MODE_PRIVATE)
    val sessionId = prefs.getString("JSESSIONID", null)

    // Получение списка доступности
    LaunchedEffect(Unit) {
        scope.launch(Dispatchers.IO) {
            val request = Request.Builder()
                .url("http://fast-door.ru/api/orders/create")
                .addHeader("Cookie", "JSESSIONID=$sessionId")
                .get()
                .build()

            try {
                val response = NetworkClient.client.newCall(request).execute()
                val body = response.body?.string()
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful && body != null) {
                        val json = JSONObject(body)
                        val list = json.getJSONArray("availabilityList")
                        val result = mutableListOf<AvailabilityDate>()
                        for (i in 0 until list.length()) {
                            val item = list.getJSONObject(i)
                            result.add(
                                AvailabilityDate(
                                    date = item.getString("date"),
                                    frontDoorQuantity = item.getInt("frontDoorQuantity"),
                                    inDoorQuantity = item.getInt("inDoorQuantity")
                                )
                            )
                        }
                        availability = result
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Ошибка сети: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // Используем LaunchedEffect для получения данных с сервера
    LaunchedEffect(orderId) {
        val response = RetrofitInstance.api.getOrder(orderId, session = "JSESSIONID=$sessionId")
        val fetchedOrder = response.orderAttribute
        order = fetchedOrder
        fullName = fetchedOrder.fullName
        phone = fetchedOrder.phone
        address = fetchedOrder.address
        dateOrder = fetchedOrder.dateOrder
        frontDoorQuantity = fetchedOrder.frontDoorQuantity
        inDoorQuantity = fetchedOrder.inDoorQuantity
        messageSeller = fetchedOrder.messageSeller
        installerName = fetchedOrder.installerName ?: ""
        messageMainInstaller = fetchedOrder.messageMainInstaller ?: ""

        if (response.role.isNotEmpty()) {
            val authority = response.role[0].authority
            prefs.edit().putString("authority", authority).apply()
        }

        // Проверка роли
        isSeller = prefs.getString("authority", "") == "ROLE_SELLER"
    }

    order?.let {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundCollor)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Редактировать заказ",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                TextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("ФИО") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                TextField(
                    value = phone,
                    onValueChange = { phone = it.filter { char -> char.isDigit() } },
                    label = { Text("Телефон") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )

                Spacer(modifier = Modifier.height(8.dp))

                TextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Адрес") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                TextField(
                    value = dateOrder,
                    onValueChange = { },
                    label = { Text("Дата доставки") },
                    readOnly = true,
                    modifier = Modifier.fillMaxWidth(),
                    trailingIcon = {
                        IconButton(onClick = { showCalendar = true }) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_calendar),
                                contentDescription = "Calendar icon",
                                colorFilter = ColorFilter.tint(brownHeader),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                )

                if (showCalendar) {
                    AlertDialog(
                        onDismissRequest = { showCalendar = false },
                        confirmButton = {},
                        dismissButton = {},
                        text = {
                            CustomCalendar(availabilityList = availability) { selectedDate ->
                                dateOrder = selectedDate
                                showCalendar = false
                            }
                        }
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                TextField(
                    value = frontDoorQuantity.toString(),
                    onValueChange = {
                        frontDoorQuantity = it.filter { char -> char.isDigit() }.toIntOrNull() ?: 0
                    },
                    label = { Text("Кол-во входных дверей") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )

                Spacer(modifier = Modifier.height(8.dp))

                TextField(
                    value = inDoorQuantity.toString(),
                    onValueChange = {
                        inDoorQuantity = it.filter { char -> char.isDigit() }.toIntOrNull() ?: 0
                    },
                    label = { Text("Кол-во межкомнатных дверей") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )

                Spacer(modifier = Modifier.height(8.dp))

                TextField(
                    value = messageSeller,
                    onValueChange = { messageSeller = it },
                    label = { Text("Комментарий продавца") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                TextField(
                    value = installerName,
                    onValueChange = { installerName = it },
                    label = { Text("Установщик") },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isSeller
                )

                Spacer(modifier = Modifier.height(8.dp))

                TextField(
                    value = messageMainInstaller,
                    onValueChange = { messageMainInstaller = it },
                    label = { Text("Комментарий установщика") },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isSeller
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        val updatedOrder = OrderItem(
                            id = order?.id ?: orderId,
                            fullName = fullName,
                            phone = phone,
                            address = address,
                            dateOrder = dateOrder,
                            frontDoorQuantity = frontDoorQuantity,
                            inDoorQuantity = inDoorQuantity,
                            messageSeller = messageSeller,
                            installerName = installerName,
                            messageMainInstaller = messageMainInstaller,
                            nickname = order?.nickname
                        )

                        coroutineScope.launch {
                            try {
                                val response = RetrofitInstance.api.patchOrder(
                                    orderId,
                                    updatedOrder,
                                    session = "JSESSIONID=$sessionId"
                                )
                                if (response.isSuccessful) {
                                    navController.popBackStack()
                                } else {
                                    println("Ошибка при обновлении заказа: ${response.code()}")
                                }
                            } catch (e: Exception) {
                                println("Ошибка: ${e.message}")
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = brownHeader),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Сохранить", color = Color.White)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun EditOrderScreenPreview() {
    val navController = rememberNavController()
    EditOrderScreen(navController = navController, orderId = 41)
}
