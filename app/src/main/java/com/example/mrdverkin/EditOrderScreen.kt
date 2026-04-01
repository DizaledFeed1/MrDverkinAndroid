//package com.example.mrdverkin
//
//import android.content.Context
//import android.widget.Toast
//import androidx.compose.foundation.Image
//import androidx.compose.foundation.background
//import androidx.compose.foundation.layout.*
//import androidx.compose.foundation.rememberScrollState
//import androidx.compose.foundation.text.KeyboardOptions
//import androidx.compose.foundation.verticalScroll
//import androidx.compose.material3.*
//import androidx.compose.runtime.*
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.graphics.ColorFilter
//import androidx.compose.ui.platform.LocalContext
//import androidx.compose.ui.res.painterResource
//import androidx.compose.ui.text.font.FontWeight
//import androidx.compose.ui.text.input.KeyboardType
//import androidx.compose.ui.unit.dp
//import androidx.compose.ui.unit.sp
//import androidx.navigation.NavController
//import androidx.navigation.compose.rememberNavController
//import androidx.compose.ui.tooling.preview.Preview
//import com.example.mrdverkin.dto.InstallersDto
//import com.example.mrdverkin.dto.OrderItem
//import com.example.mrdverkin.dto.RetrofitInstance
//import com.example.mrdverkin.security.NetworkClient
//import kotlinx.coroutines.Dispatchers
//import kotlinx.coroutines.launch
//import kotlinx.coroutines.withContext
//import okhttp3.Request
//import org.json.JSONObject
//
//private val backgroundCollor = Color(0xFFE9D6C7)
//private val brownHeader = Color(0xFF4E3629)
//
//
//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//fun EditOrderScreen(navController: NavController, orderId: Int) {
//    // переменные для отображения
//    var order by remember { mutableStateOf<OrderItem?>(null) }
//    var fullName by remember { mutableStateOf("") }
//    var phone by remember { mutableStateOf("") }
//    var address by remember { mutableStateOf("") }
//    var dateOrder by remember { mutableStateOf("") }
//    var frontDoorQuantity by remember { mutableIntStateOf(0) }
//    var inDoorQuantity by remember { mutableIntStateOf(0) }
//    var messageSeller by remember { mutableStateOf("") }
//    var installerName by remember { mutableStateOf("") }
//    var messageMainInstaller by remember { mutableStateOf("") }
//    var installers by remember { mutableStateOf<List<InstallersDto>>(emptyList()) }
//
//    var isSeller by remember { mutableStateOf(false) }
//    val coroutineScope = rememberCoroutineScope()
//    var showCalendar by remember { mutableStateOf(false) }
//    val scope = rememberCoroutineScope()
//    var expanded by remember { mutableStateOf(false) }
//
//    val context = LocalContext.current
//    val prefs = context.getSharedPreferences("session", Context.MODE_PRIVATE)
//    val sessionId = prefs.getString("JSESSIONID", null)
//
//    val baseUrl = BuildConfig.BASE_URL
//
//
//    fun loadInstallers() {
//        // Получение списка доступности
//        scope.launch(Dispatchers.IO) {
//            val request = Request.Builder()
//                .url("${baseUrl}listInstallers")
//                .addHeader("Cookie", "JSESSIONID=$sessionId")
//                .get()
//                .build()
//
//            try {
//                val response = NetworkClient.client.newCall(request).execute()
//                val body = response.body?.string()
//                withContext(Dispatchers.Main) {
//                    if (response.isSuccessful && body != null) {
//                        val json = JSONObject(body)
//                        val list = json.getJSONArray("installers")
//                        val result = mutableListOf<InstallersDto>()
//                        for (i in 0 until list.length()) {
//                            val item = list.getJSONObject(i)
//                            result.add(
//                                InstallersDto(
//                                    id = item.getInt("id"),
//                                    fullName = item.getString("fullName"),
//                                    phone = item.getString("phone")
//                                )
//                            )
//                        }
//                        installers = result
//                    }
//                }
//            } catch (e: Exception) {
//                withContext(Dispatchers.Main) {
//                    Toast.makeText(
//                        context,
//                        "Ошибка сети: ${e.localizedMessage}",
//                        Toast.LENGTH_SHORT
//                    ).show()
//                }
//            }
//        }
//    }
//
//    LaunchedEffect(orderId) {
//        val response = RetrofitInstance.api.getOrder(orderId, session = "JSESSIONID=$sessionId")
//        val fetchedOrder = response.orderAttribute
//        order = fetchedOrder
//        fullName = fetchedOrder.fullName
//        phone = fetchedOrder.phone
//        address = fetchedOrder.address
//        dateOrder = fetchedOrder.dateOrder
//        frontDoorQuantity = fetchedOrder.frontDoorQuantity
//        inDoorQuantity = fetchedOrder.inDoorQuantity
//        messageSeller = fetchedOrder.messageSeller
//        installerName = fetchedOrder.installerName ?: ""
//        messageMainInstaller = fetchedOrder.messageMainInstaller ?: ""
//
//        if (response.role.isNotEmpty()) {
//            val authority = response.role[0].authority
//            prefs.edit().putString("authority", authority).apply()
//        }
//
//        // Проверка роли
//        isSeller = prefs.getString("authority", "") == "ROLE_SELLER"
//
//        if (!isSeller) loadInstallers()
//    }
//
//    order?.let {
//        Box(
//            modifier = Modifier
//                .fillMaxSize()
//                .background(backgroundCollor)
//                .padding(16.dp),
//            contentAlignment = Alignment.Center
//        ) {
//            Column(
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .verticalScroll(rememberScrollState())
//                    .padding(16.dp),
//                horizontalAlignment = Alignment.CenterHorizontally
//            ) {
//                Text(
//                    text = "Редактировать заказ",
//                    fontSize = 24.sp,
//                    fontWeight = FontWeight.Bold,
//                    modifier = Modifier.padding(bottom = 16.dp)
//                )
//
//                TextField(
//                    value = fullName,
//                    onValueChange = { fullName = it },
//                    label = { Text("ФИО") },
//                    modifier = Modifier.fillMaxWidth(),
//                    enabled = isSeller
//                )
//
//                Spacer(modifier = Modifier.height(8.dp))
//
//                TextField(
//                    value = phone,
//                    onValueChange = { phone = it.filter { char -> char.isDigit() } },
//                    label = { Text("Телефон") },
//                    modifier = Modifier.fillMaxWidth(),
//                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
//                    enabled = isSeller
//                )
//
//                Spacer(modifier = Modifier.height(8.dp))
//
//                TextField(
//                    value = address,
//                    onValueChange = { address = it },
//                    label = { Text("Адрес") },
//                    modifier = Modifier.fillMaxWidth(),
//                    enabled = isSeller
//                )
//
//                Spacer(modifier = Modifier.height(8.dp))
//
//                TextField(
//                    value = dateOrder,
//                    onValueChange = { },
//                    label = { Text("Дата доставки") },
//                    readOnly = true,
//                    modifier = Modifier.fillMaxWidth(),
//                    trailingIcon = {
//                        IconButton(onClick = { showCalendar = true },
//                            enabled = isSeller) {
//                            Image(
//                                painter = painterResource(id = R.drawable.ic_calendar),
//                                contentDescription = "Calendar icon",
//                                colorFilter = ColorFilter.tint(brownHeader),
//                                modifier = Modifier.size(24.dp)
//                            )
//                        }
//                    },
//                    enabled = isSeller
//                )
//
//                Spacer(modifier = Modifier.height(8.dp))
//
//                TextField(
//                    value = frontDoorQuantity.toString(),
//                    onValueChange = {
//                        frontDoorQuantity = it.filter { char -> char.isDigit() }.toIntOrNull() ?: 0
//                    },
//                    label = { Text("Кол-во входных дверей") },
//                    modifier = Modifier.fillMaxWidth(),
//                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
//                    enabled = isSeller
//                )
//
//                Spacer(modifier = Modifier.height(8.dp))
//
//                TextField(
//                    value = inDoorQuantity.toString(),
//                    onValueChange = {
//                        inDoorQuantity = it.filter { char -> char.isDigit() }.toIntOrNull() ?: 0
//                    },
//                    label = { Text("Кол-во межкомнатных дверей") },
//                    modifier = Modifier.fillMaxWidth(),
//                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
//                    enabled = isSeller
//                )
//
//                Spacer(modifier = Modifier.height(8.dp))
//
//                TextField(
//                    value = messageSeller,
//                    onValueChange = { messageSeller = it },
//                    label = { Text("Комментарий продавца") },
//                    modifier = Modifier.fillMaxWidth(),
//                    enabled = isSeller
//                )
//
//                Spacer(modifier = Modifier.height(8.dp))
//
//                ExposedDropdownMenuBox(
//                    expanded = expanded,
//                    onExpandedChange = { expanded = !expanded },
//                    modifier = Modifier.fillMaxWidth()
//                ) {
//                    TextField(
//                        value = installerName,
//                        onValueChange = {},
//                        readOnly = true,
//                        enabled = !isSeller,
//                        label = { Text("Установщик") },
//                        trailingIcon = {
//                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
//                        },
//                        modifier = Modifier
//                            .menuAnchor()
//                            .fillMaxWidth()
//                    )
//
//                    ExposedDropdownMenu(
//                        expanded = expanded,
//                        onDismissRequest = { expanded = false }
//                    ) {
//                        installers.forEach { installer ->
//                            DropdownMenuItem(
//                                text = { Text(installer.fullName) },
//                                onClick = {
//                                    installerName = installer.fullName
//                                    expanded = false
//                                }
//                            )
//                        }
//                    }
//                }
//
//                Spacer(modifier = Modifier.height(8.dp))
//
//                TextField(
//                    value = messageMainInstaller,
//                    onValueChange = { messageMainInstaller = it },
//                    label = { Text("Комментарий установщика") },
//                    modifier = Modifier.fillMaxWidth(),
//                    enabled = !isSeller
//                )
//
//                Spacer(modifier = Modifier.height(16.dp))
//
//                Button(
//                    onClick = {
//                        val updatedOrder = OrderItem(
//                            id = order?.id ?: orderId,
//                            fullName = fullName,
//                            phone = phone,
//                            address = address,
//                            dateOrder = dateOrder,
//                            frontDoorQuantity = frontDoorQuantity,
//                            inDoorQuantity = inDoorQuantity,
//                            messageSeller = messageSeller,
//                            installerName = installerName,
//                            messageMainInstaller = messageMainInstaller,
//                            nickname = order?.nickname
//                        )
//
//                        coroutineScope.launch {
//                            try {
//                                val response = RetrofitInstance.api.patchOrder(
//                                    orderId,
//                                    updatedOrder,
//                                    session = "JSESSIONID=$sessionId"
//                                )
//                                if (response.isSuccessful) {
//                                    navController.popBackStack()
//                                } else {
//                                    println("Ошибка при обновлении заказа: ${response.code()}")
//                                }
//                            } catch (e: Exception) {
//                                println("Ошибка: ${e.message}")
//                            }
//                        }
//                    },
//                    colors = ButtonDefaults.buttonColors(containerColor = brownHeader),
//                    modifier = Modifier.fillMaxWidth()
//                ) {
//                    Text("Сохранить", color = Color.White)
//                }
//            }
//        }
//    }
//}
//
//@Preview(showBackground = true)
//@Composable
//fun EditOrderScreenPreview() {
//    val navController = rememberNavController()
//    EditOrderScreen(navController = navController, orderId = 41)
//}
