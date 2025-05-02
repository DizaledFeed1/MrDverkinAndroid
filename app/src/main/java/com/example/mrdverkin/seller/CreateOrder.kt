package com.example.mrdverkin.seller

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.mrdverkin.dto.AvailabilityDate
import com.example.mrdverkin.dto.CustomCalendar
import com.example.mrdverkin.security.NetworkClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import com.example.mrdverkin.R




private val buttonColor = Color(0xFF4E3629)
private val backgroundCollor = Color(0xFFE9D6C7)
private val rectangleCollor = Color(0xFFE0E5EC)
private val brownTransparent = buttonColor.copy(alpha = 0.6f)


    @Composable
    fun RectandleCreate(color: Color,navController : NavController) {
        val context = LocalContext.current
        var showCalendar by remember { mutableStateOf(false) }
        val scope = rememberCoroutineScope()


        var availability by remember { mutableStateOf<List<AvailabilityDate>>(emptyList()) }

        LaunchedEffect(Unit) {
            scope.launch(Dispatchers.IO) {
                val request = Request.Builder()
                    .url("http://fast-door.ru/api/orders/create") // или другой путь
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
                        println("Ошибка сети: ${e.localizedMessage}")
                    }
                }
            }
        }

        // Переменные для хранения текста из полей ввода
        var fullName by remember { mutableStateOf("") }
        var address by remember { mutableStateOf("") }
        var phoneNumber by remember { mutableStateOf("") }
        var comment by remember { mutableStateOf("") }
        var dataOrder by remember { mutableStateOf("") }
        var frontDoor by remember { mutableStateOf("") }
        var inDoor by remember { mutableStateOf("") }

        Box(
            modifier = Modifier
                .width(350.dp)
                .height(732.dp)
                .background(
                    color = color,
                    shape = RoundedCornerShape(20.dp)
                )
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Заполните данные о заказе",
                    style = TextStyle(
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = buttonColor
                    ),
                    modifier = Modifier.padding(bottom = 22.dp)
                )

                // Заголовок "Данные заказчика" слева
                Text(
                    text = "Данные заказчика",
                    style = TextStyle(
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = buttonColor
                    ),
                    modifier = Modifier
                        .align(Alignment.Start) // Выравнивание текста по левому краю
                        .padding(bottom = 8.dp)
                )

                // Поля ввода
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("ФИО",
                        color = brownTransparent,
                        style = TextStyle(fontWeight = FontWeight.ExtraBold),
                        fontSize = 18.sp) },
                    shape = RoundedCornerShape(30.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                )

                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Адрес",
                        color = brownTransparent,
                        style = TextStyle(fontWeight = FontWeight.ExtraBold),
                        fontSize = 18.sp) },
                    shape = RoundedCornerShape(30.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                )

                OutlinedTextField(
                    value = phoneNumber,
                    onValueChange = { phoneNumber = it },
                    label = { Text("Номер телефона",
                        color = brownTransparent,
                        style = TextStyle(fontWeight = FontWeight.ExtraBold),
                        fontSize = 18.sp) },
                    shape = RoundedCornerShape(30.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                )

                OutlinedTextField(
                    value = comment,
                    onValueChange = { comment = it },
                    label = { Text("Комментарий",
                        color = brownTransparent,
                        style = TextStyle(fontWeight = FontWeight.ExtraBold),
                        fontSize = 18.sp
                    )
                            },
                    shape = RoundedCornerShape(30.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                )

                Text(
                    text = "Прочие данные",
                    style = TextStyle(
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = buttonColor
                    ),
                    modifier = Modifier
                        .align(Alignment.Start) // Выравнивание текста по левому краю
                        .padding(bottom = 8.dp)
                )

                OutlinedTextField(
                    value = dataOrder,
                    onValueChange = { },
                    label = {
                        Text(
                            "Дата доставки",
                            color = brownTransparent,
                            style = TextStyle(fontWeight = FontWeight.ExtraBold),
                            fontSize = 18.sp
                        )
                    },
                    readOnly = true,
                    shape = RoundedCornerShape(30.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    trailingIcon = {
                        IconButton(onClick = { showCalendar = true }) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_calendar),
                                contentDescription = "Calendar icon",
                                colorFilter = ColorFilter.tint(buttonColor), // Заменить на нужный цвет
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
                                dataOrder = selectedDate
                                showCalendar = false
                            }
                        }
                    )
                }

                OutlinedTextField(
                    value = frontDoor,
                    onValueChange = { frontDoor = it.filter { it.isDigit() } },
                    label = { Text("Кол-во входных дверей",
                        color = brownTransparent,
                        style = TextStyle(fontWeight = FontWeight.ExtraBold),
                        fontSize = 18.sp
                    ) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(30.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                )

                OutlinedTextField(
                    value = inDoor,
                    onValueChange = { inDoor = it.filter { it.isDigit() } },
                    label = { Text(
                        "Кол-во межкомнатных дверей",
                        color = brownTransparent,
                        style = TextStyle(fontWeight = FontWeight.ExtraBold),
                        fontSize = 18.sp
                    ) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(30.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = {
                        // собираем JSON и шлем запрос
                        scope.launch(Dispatchers.IO) {

                            val json = JSONObject().apply {
                                put("fullName", fullName)
                                put("address", address)
                                put("phone", phoneNumber)
                                put("messageSeller", comment)
                                put("dateOrder", dataOrder)                // Убедись, что dataOrder в формате YYYY-MM-DD
                                put("frontDoorQuantity", frontDoor.toIntOrNull() ?: 0)
                                put("inDoorQuantity", inDoor.toIntOrNull() ?: 0)
                            }
                            val mediaType = "application/json; charset=utf-8".toMediaType()
                            val body = json.toString().toRequestBody(mediaType)
                            val request = Request.Builder()
                                .url("http://fast-door.ru/api/orders/create")
                                .post(body)
                                .build()
                            try {
                                val response = NetworkClient.client.newCall(request).execute()
                                withContext(Dispatchers.Main) {
                                    if (response.isSuccessful) {
                                        navController.navigate("order_success_screen")
                                    } else {
                                        val errorMessage = JSONObject(response.body?.string() ?: "{}").getString("message")
                                        Toast.makeText(context, errorMessage, Toast.LENGTH_LONG).show()
                                    }
                                }
                            } catch (e: Exception) {
                                withContext(Dispatchers.Main) {
                                    println("Сеть: ${e.localizedMessage}")
                                    Toast.makeText(context, "Сеть: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                                }
                            }
                        }
                    },
                    shape = RoundedCornerShape(30.dp),
                    modifier = Modifier
                        .width(281.dp)
                        .height(46.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = buttonColor)
                ) {
                    Text(
                        text = "Подтвердить заказ",
                        style = TextStyle(
                            fontSize = 18.sp,
                            color = backgroundCollor
                        )
                    )
                }
            }
        }
    }

    @Preview(showBackground = true)
    @Composable
    fun PreviewCreateScreen() {
        val navController = rememberNavController()
        CreateScreen(navController)
    }

    @Composable
    fun CreateScreen(navController: NavController) {
        Column(modifier = Modifier.fillMaxSize()) {

            // 2) А контент и фон только в оставшейся области
            Column(
                modifier = Modifier
                    .weight(1f)                    // займёт всё свободное место
                    .fillMaxWidth()
                    .background(backgroundCollor), // фон — только этой части
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            )
            {
                RectandleCreate(rectangleCollor, navController)
            }
        }
    }