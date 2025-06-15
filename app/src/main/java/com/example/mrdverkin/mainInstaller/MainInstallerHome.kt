package com.example.mrdverkin.mainInstaller

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.mrdverkin.admin.AdminHome
import com.example.mrdverkin.admin.OrderCard
import com.example.mrdverkin.admin.loadOrders
import com.example.mrdverkin.admin.sortOrdersByNickname
import com.example.mrdverkin.dto.AvailabilityDate
import com.example.mrdverkin.dto.CustomCalendar
//import com.example.mrdverkin.dto.MainInstallerResponse
import com.example.mrdverkin.dto.OrderItem
import com.example.mrdverkin.security.NetworkClient
import com.example.mrdverkin.ui.theme.Header
import com.example.mrdverkin.ui.theme.HeaderNavItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.Request
import org.json.JSONObject
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody

private val brownHeader = Color(0xFF4E3629)
private val backgroundCollor = Color(0xFFE9D6C7)
private val bacgroundBox = Color(0xFFC9C9C9)
private val brownTransparent = brownHeader.copy(alpha = 0.6f)

@Preview(showBackground = true)
@Composable
fun AdminHomePreview() {
    val navController = rememberNavController()
    MainInstallerHome(navController)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainInstallerHome(navController: NavController) {
    val context = LocalContext.current
    var orders by remember { mutableStateOf<List<OrderItem>>(emptyList()) }
    var page by remember { mutableStateOf(0) }
    var totalPages by remember { mutableStateOf(1) }
    var dataOrder by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val prefs = context.getSharedPreferences("session", Context.MODE_PRIVATE)
    val sessionId = prefs.getString("JSESSIONID", null)
    var availability by remember { mutableStateOf<List<AvailabilityDate>>(emptyList()) }
    var installerOptions by remember { mutableStateOf(listOf<String>()) }
//    var comment by remember { mutableStateOf("") }
//
//    var expanded by remember { mutableStateOf(false) }
//    var selectedInstaller by remember { mutableStateOf("") }

    var selectedInstallers by remember { mutableStateOf(mutableMapOf<Int, String>()) }
    var comments by remember { mutableStateOf(mutableMapOf<Int, String>()) }
    var expandedDropdowns by remember { mutableStateOf(mutableMapOf<Int, Boolean>()) }


    val mainInstallerNavItems = listOf(
        HeaderNavItem("Установщики", "list_installers_screen"),
        HeaderNavItem("Список заказов", "list_orders_seller_screen")
    )

    // Функция для загрузки данных
    suspend fun loadData() {
        withContext(Dispatchers.IO) {
            try {
                val request = Request.Builder()
                    .url("http://fast-door.ru/api/mainInstaller")
                    .addHeader("Cookie", "JSESSIONID=$sessionId")
                    .get()
                    .build()

                val resp = NetworkClient.client.newCall(request).execute()
                val body = resp.body?.string()

                if (resp.isSuccessful && body != null) {
                    val json = JSONObject(body)

                    val datesArr = json.getJSONArray("availabilityList")
                    val newAvailability = List(datesArr.length()) { i ->
                        datesArr.getJSONObject(i).run {
                            AvailabilityDate(
                                date = getString("date"),
                                frontDoorQuantity = getInt("frontDoorQuantity"),
                                inDoorQuantity = getInt("inDoorQuantity")
                            )
                        }
                    }

                    val ordersArr = json.getJSONArray("orders")
                    val newOrders = List(ordersArr.length()) { i ->
                        ordersArr.getJSONObject(i).run {
                            OrderItem(
                                id = getInt("id"),
                                fullName = getString("fullName"),
                                phone = getString("phone"),
                                address = getString("address"),
                                messageSeller = optString("messageSeller", ""),
                                frontDoorQuantity = getInt("frontDoorQuantity"),
                                inDoorQuantity = getInt("inDoorQuantity"),
                                installerName = optString("installerName", null),
                                messageMainInstaller = run {
                                    val rawMessage = optString("messageMainInstaller", "")
                                    if (rawMessage == "null") "" else rawMessage
                                },
                                dateOrder = getString("dateOrder"),
                                nickname = getString("nickname")
                            )
                        }
                    }

                    val instArr = json.getJSONArray("installers")
                    val newInstallers = List(instArr.length()) { i ->
                        instArr.getJSONObject(i).getString("fullName")
                    }

                    withContext(Dispatchers.Main) {
                        availability = newAvailability
                        orders = newOrders
                        installerOptions = newInstallers
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(context, "Ошибка ${resp.code}", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        context,
                        "Ошибка сети: ${e.localizedMessage}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }


    LaunchedEffect(Unit) {
        loadData()
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundCollor)
    ) {
        item {
            // Header
            Header(navController = navController, navItems = mainInstallerNavItems)
        }
        item {
            // Календарь с белым фоном и адаптацией
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(backgroundCollor)
                    .padding(top = 40.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.9f)
                            .height((0.35f * LocalContext.current.resources.displayMetrics.heightPixels / LocalContext.current.resources.displayMetrics.density).dp)
                            .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                            .background(bacgroundBox)
                            .padding(0.dp)
                    ) {
                        CustomCalendar(
                            availabilityList = availability,
                            onDateSelected = { selectedDate ->
                                dataOrder = selectedDate
                            }
                        )
                    }
                }
            }
        }

        // Здесь можно добавить другие элементы (например, список заказов)
        item {
            // Заголовок "Заказы:" выровнен по ширине и левому краю с календарём
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(backgroundCollor)
                    .padding(horizontal = (LocalContext.current.resources.displayMetrics.widthPixels * 0.05f / LocalContext.current.resources.displayMetrics.density).dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(bacgroundBox)
                ) {
                    // Верхняя граница
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(Color(0xFF8D8C8C))
                    )
                    // Основной контент с текстом
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp)
                            .padding(start = 16.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Text(
                            text = "Заказы:",
                            color = brownHeader,
                            style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold),
                        )
                    }
                    // Нижняя граница
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(Color(0xFF8D8C8C))
                    )
                }
            }
        }
        item {
            // Прокручиваемая область заказов
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(400.dp) // или другой размер, можно сделать адаптивным
                    .padding(horizontal = (LocalContext.current.resources.displayMetrics.widthPixels * 0.05f / LocalContext.current.resources.displayMetrics.density).dp)
                    .clip(RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp))
                    .background(bacgroundBox)
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp)
                ) {
                    items(orders) { order ->
                        Column(modifier = Modifier.fillMaxWidth()) {
                            // Первая строка: дата и список установщиков
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = order.dateOrder,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = brownHeader
                                )

                                val expanded = expandedDropdowns[order.id] ?: false
                                val selectedInstaller = selectedInstallers[order.id] ?: ""

                                ExposedDropdownMenuBox(
                                    expanded = expanded,
                                    onExpandedChange = {
                                        expandedDropdowns = expandedDropdowns.toMutableMap()
                                            .also { it[order.id] = !expanded }
                                    }
                                ) {
                                    TextField(
                                        value = selectedInstaller,
                                        onValueChange = {},
                                        readOnly = true,
                                        placeholder = {
                                            Text(
                                                text = "Установщик",
                                                style = TextStyle(fontSize = 15.sp) // уменьшенный размер шрифта
                                            )
                                        },
                                        trailingIcon = {
                                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                                        },
                                        modifier = Modifier
                                            .menuAnchor()
                                            .height(50.dp)
                                            .width(245.dp)
                                    )
                                    ExposedDropdownMenu(
                                        expanded = expanded,
                                        onDismissRequest = {
                                            expandedDropdowns = expandedDropdowns.toMutableMap()
                                                .also { it[order.id] = false }
                                        }
                                    ) {
                                        installerOptions.forEach { option ->
                                            DropdownMenuItem(
                                                text = { Text(option) },
                                                onClick = {
                                                    selectedInstallers =
                                                        selectedInstallers.toMutableMap()
                                                            .also { it[order.id] = option }
                                                    expandedDropdowns =
                                                        expandedDropdowns.toMutableMap()
                                                            .also { it[order.id] = false }
                                                }
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Вторая строка: Входные, Межкомнатные и Комментарий
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Блок с В: и М:
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "В: ${order.frontDoorQuantity}",
                                        fontWeight = FontWeight.Bold,
                                        color = brownHeader,
                                        fontSize = 18.sp,
                                        modifier = Modifier.padding(end = 16.dp)
                                    )
                                    Text(
                                        text = "М: ${order.inDoorQuantity}",
                                        fontWeight = FontWeight.Bold,
                                        color = brownHeader,
                                        fontSize = 18.sp
                                    )
                                }

                                // Комментарий справа
                                TextField(
                                    value = comments[order.id] ?: "",
                                    onValueChange = { newValue ->
                                        comments =
                                            comments.toMutableMap().also { it[order.id] = newValue }
                                    },
                                    placeholder = { Text("Комментарий") },
                                    modifier = Modifier
                                        .weight(2f)
                                        .height(50.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Кнопка Подтвердить
                            Button(
                                onClick = {
                                    val selectedInstaller = selectedInstallers[order.id] ?: ""
                                    val comment = comments[order.id] ?: ""
                                    if (selectedInstaller.isBlank()) {
                                        Toast.makeText(
                                            context,
                                            "Выберите установщика",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                        return@Button
                                    }

                                    scope.launch(Dispatchers.IO) {
                                        try {
                                            val json = JSONObject().apply {
                                                put("orderId", order.id)
                                                put("installerFullName", selectedInstaller)
                                                put("installerComment", comment)
                                            }

                                            val mediaType =
                                                "application/json; charset=utf-8".toMediaType()
                                            val body = json.toString().toRequestBody(mediaType)

                                            val request = Request.Builder()
                                                .url("http://fast-door.ru/api/mainInstaller")
                                                .post(body)
                                                .addHeader("accept", "*/*")
                                                .addHeader("Content-Type", "application/json")
                                                .addHeader("Cookie", "JSESSIONID=$sessionId")
                                                .build()

                                            val response =
                                                NetworkClient.client.newCall(request).execute()

                                            withContext(Dispatchers.Main) {
                                                if (response.isSuccessful) {
                                                    Toast.makeText(
                                                        context,
                                                        "Заказ ${order.id} подтверждён для $selectedInstaller",
                                                        Toast.LENGTH_SHORT
                                                    ).show()
                                                } else {
                                                    Toast.makeText(
                                                        context,
                                                        "Ошибка сервера: ${response.code}",
                                                        Toast.LENGTH_SHORT
                                                    ).show()
                                                }
                                            }
                                        } catch (e: Exception) {
                                            withContext(Dispatchers.Main) {
                                                Toast.makeText(
                                                    context,
                                                    "Ошибка сети: ${e.localizedMessage}",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = brownHeader)
                            ) {
                                Text("Подтвердить", color = Color.White)
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                }
            }
        }
    }
}

