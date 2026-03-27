//package com.example.mrdverkin.seller
//
//import android.content.Context
//import androidx.compose.foundation.background
//import androidx.compose.foundation.layout.Arrangement
//import androidx.compose.foundation.layout.Column
//import androidx.compose.foundation.layout.fillMaxSize
//import androidx.compose.foundation.layout.fillMaxWidth
//import androidx.compose.foundation.layout.height
//import androidx.compose.foundation.layout.padding
//import androidx.compose.foundation.shape.RoundedCornerShape
//import androidx.compose.foundation.text.KeyboardOptions
//import androidx.compose.material3.Button
//import androidx.compose.material3.ButtonDefaults
//import androidx.compose.material3.OutlinedTextField
//import androidx.compose.material3.Text
//import androidx.compose.runtime.Composable
//import androidx.compose.runtime.getValue
//import androidx.compose.runtime.mutableStateOf
//import androidx.compose.runtime.remember
//import androidx.compose.runtime.setValue
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.text.TextStyle
//import androidx.compose.ui.text.font.FontWeight
//import androidx.compose.ui.text.input.KeyboardType
//import androidx.compose.ui.unit.dp
//import androidx.compose.ui.unit.sp
//import android.widget.Toast
//import androidx.compose.foundation.Image
//import androidx.compose.foundation.layout.Box
//import androidx.compose.foundation.layout.fillMaxHeight
//import androidx.compose.foundation.layout.navigationBarsPadding
//import androidx.compose.foundation.layout.size
//import androidx.compose.foundation.layout.wrapContentWidth
//import androidx.compose.foundation.rememberScrollState
//import androidx.compose.foundation.verticalScroll
//import androidx.compose.material3.IconButton
//import androidx.compose.runtime.LaunchedEffect
//import androidx.compose.runtime.rememberCoroutineScope
//import androidx.compose.ui.graphics.ColorFilter
//import androidx.compose.ui.platform.LocalConfiguration
//import androidx.compose.ui.platform.LocalContext
//import androidx.compose.ui.res.painterResource
//import androidx.compose.ui.window.Dialog
//import androidx.compose.ui.window.DialogProperties
//import androidx.navigation.NavController
//import com.example.mrdverkin.BuildConfig
//import com.example.mrdverkin.dto.AvailabilityDate
//import com.example.mrdverkin.dto.CustomCalendar
//import com.example.mrdverkin.security.NetworkClient
//import kotlinx.coroutines.Dispatchers
//import kotlinx.coroutines.launch
//import kotlinx.coroutines.withContext
//import okhttp3.MediaType.Companion.toMediaType
//import okhttp3.Request
//import okhttp3.RequestBody.Companion.toRequestBody
//import org.json.JSONObject
//import com.example.mrdverkin.R
//
//private val buttonColor = Color(0xFF4E3629)
//private val backgroundCollor = Color(0xFFE9D6C7)
//private val rectangleCollor = Color(0xFFE0E5EC)
//private val brownTransparent = buttonColor.copy(alpha = 0.6f)
//private val baseUrl = BuildConfig.BASE_URL
//
//
//@Composable
//fun RectandleCreate(color: Color, navController: NavController) {
//    val context = LocalContext.current
//    val configuration = LocalConfiguration.current
//    val screenWidthDp = configuration.screenWidthDp
//
//    // Адаптивные размеры
//    val baseFontSize = when {
//        screenWidthDp < 360 -> 14.sp
//        screenWidthDp < 480 -> 16.sp
//        else -> 18.sp
//    }
//    val smallFontSize = baseFontSize * 0.8f
//    val labelFontSize = baseFontSize * 0.9f
//    val paddingHorizontal = when {
//        screenWidthDp < 360 -> 12.dp
//        screenWidthDp < 480 -> 16.dp
//        else -> 20.dp
//    }
//    val elementWidthFraction = when {
//        screenWidthDp < 360 -> 0.95f
//        screenWidthDp < 480 -> 0.9f
//        else -> 0.85f
//    }
//
//    var showCalendar by remember { mutableStateOf(false) }
//    val scope = rememberCoroutineScope()
//    var availability by remember { mutableStateOf<List<AvailabilityDate>>(emptyList()) }
//    val prefs = context.getSharedPreferences("session", Context.MODE_PRIVATE)
//    val sessionId = prefs.getString("JSESSIONID", null)
//
//    // Получение списка доступности
//    LaunchedEffect(Unit) {
//        scope.launch(Dispatchers.IO) {
//            val request = Request.Builder()
//                .url("${baseUrl}orders/create")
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
//                        val list = json.getJSONArray("availabilityList")
//                        val result = mutableListOf<AvailabilityDate>()
//                        for (i in 0 until list.length()) {
//                            val item = list.getJSONObject(i)
//                            result.add(
//                                AvailabilityDate(
//                                    date = item.getString("date"),
//                                    frontDoorQuantity = item.getInt("frontDoorQuantity"),
//                                    inDoorQuantity = item.getInt("inDoorQuantity"),
//                                    available = item.getString("available").toBoolean()
//                                )
//                            )
//                        }
//                        availability = result
//                    }
//                }
//            } catch (e: Exception) {
//                withContext(Dispatchers.Main) {
//                    Toast.makeText(context, "Ошибка сети: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
//                }
//            }
//        }
//    }
//
//    // Поля ввода
//    var fullName by remember { mutableStateOf("") }
//    var address by remember { mutableStateOf("") }
//    var phoneNumber by remember { mutableStateOf("") }
//    var comment by remember { mutableStateOf("") }
//    var dataOrder by remember { mutableStateOf("") }
//    var frontDoor by remember { mutableStateOf("") }
//    var inDoor by remember { mutableStateOf("") }
//
//    Column(
//        modifier = Modifier
//            .fillMaxWidth()
//            .background(color = color, shape = RoundedCornerShape(20.dp))
//            .padding(paddingHorizontal)
//            .verticalScroll(rememberScrollState())
//            .wrapContentWidth(Alignment.CenterHorizontally),
//        horizontalAlignment = Alignment.CenterHorizontally
//    ) {
//        Text(
//            text = "Заполните данные о заказе",
//            fontSize = baseFontSize,
//            fontWeight = FontWeight.Bold,
//            color = buttonColor,
//            modifier = Modifier.padding(bottom = 22.dp)
//        )
//
//        Text(
//            text = "Данные заказчика",
//            fontSize = labelFontSize,
//            fontWeight = FontWeight.SemiBold,
//            color = buttonColor,
//            modifier = Modifier
//                .align(Alignment.Start)
//                .padding(bottom = 8.dp)
//        )
//
//        OutlinedTextField(
//            value = fullName,
//            onValueChange = { fullName = it },
//            label = { InputLabel("ФИО", fontSize = labelFontSize) },
//            shape = RoundedCornerShape(30.dp),
//            modifier = Modifier
//                .fillMaxWidth(elementWidthFraction)
//                .padding(bottom = 8.dp),
//            textStyle = TextStyle(fontSize = baseFontSize)
//        )
//
//        OutlinedTextField(
//            value = address,
//            onValueChange = { address = it },
//            label = { InputLabel("Адрес", fontSize = labelFontSize) },
//            shape = RoundedCornerShape(30.dp),
//            modifier = Modifier
//                .fillMaxWidth(elementWidthFraction)
//                .padding(bottom = 8.dp),
//            textStyle = TextStyle(fontSize = baseFontSize)
//        )
//
//        OutlinedTextField(
//            value = phoneNumber,
//            onValueChange = { phoneNumber = it },
//            label = { InputLabel("Номер телефона", fontSize = labelFontSize) },
//            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
//            shape = RoundedCornerShape(30.dp),
//            modifier = Modifier
//                .fillMaxWidth(elementWidthFraction)
//                .padding(bottom = 8.dp),
//            textStyle = TextStyle(fontSize = baseFontSize)
//        )
//
//        OutlinedTextField(
//            value = comment,
//            onValueChange = { comment = it },
//            label = { InputLabel("Комментарий", fontSize = labelFontSize) },
//            shape = RoundedCornerShape(30.dp),
//            modifier = Modifier
//                .fillMaxWidth(elementWidthFraction)
//                .padding(bottom = 16.dp),
//            textStyle = TextStyle(fontSize = baseFontSize)
//        )
//
//        Text(
//            text = "Прочие данные",
//            fontSize = labelFontSize,
//            fontWeight = FontWeight.SemiBold,
//            color = buttonColor,
//            modifier = Modifier.align(Alignment.Start).padding(bottom = 8.dp)
//        )
//
//        OutlinedTextField(
//            value = dataOrder,
//            onValueChange = { },
//            label = { InputLabel("Дата доставки", fontSize = labelFontSize) },
//            readOnly = true,
//            shape = RoundedCornerShape(30.dp),
//            modifier = Modifier
//                .fillMaxWidth(elementWidthFraction)
//                .padding(bottom = 16.dp),
//            trailingIcon = {
//                IconButton(onClick = { showCalendar = true }) {
//                    Image(
//                        painter = painterResource(id = R.drawable.ic_calendar),
//                        contentDescription = "Calendar icon",
//                        colorFilter = ColorFilter.tint(buttonColor),
//                        modifier = Modifier.size((baseFontSize.value * 1.5).dp)
//                    )
//                }
//            },
//            textStyle = TextStyle(fontSize = baseFontSize)
//        )
//
//        if (showCalendar) {
//            Dialog(onDismissRequest = { showCalendar = false },
//                properties = DialogProperties(usePlatformDefaultWidth = false)) {
//                Box(modifier = Modifier
//                    .fillMaxWidth(0.9f)
//                    .fillMaxHeight(0.5f)
//                    .background(Color.White)
//                ){
//                    CustomCalendar(availabilityList = availability) {selectedDate ->
//                        dataOrder = selectedDate
//                        showCalendar = false}
//                }
//            }
//        }
//
//
//        OutlinedTextField(
//            value = frontDoor,
//            onValueChange = { frontDoor = it.filter { it.isDigit() } },
//            label = { InputLabel("Кол-во входных дверей",fontSize = labelFontSize) },
//            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
//            shape = RoundedCornerShape(30.dp),
//            modifier = Modifier
//                .fillMaxWidth(elementWidthFraction)
//                .padding(bottom = 16.dp)
//        )
//
//        OutlinedTextField(
//            value = inDoor,
//            onValueChange = { inDoor = it.filter { it.isDigit() } },
//            label = { InputLabel("Кол-во межкомнатных дверей",fontSize = labelFontSize) },
//            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
//            shape = RoundedCornerShape(30.dp),
//            modifier = Modifier
//                .fillMaxWidth(elementWidthFraction)
//                .padding(bottom = 16.dp)
//        )
//
//        Button(
//            onClick = {
//                scope.launch(Dispatchers.IO) {
//                    val json = JSONObject().apply {
//                        put("fullName", fullName)
//                        put("address", address)
//                        put("phone", phoneNumber)
//                        put("messageSeller", comment)
//                        put("dateOrder", dataOrder)
//                        put("doorLimits", JSONObject().apply {
//                            put("limitDate", dataOrder)
//                        })
//                        put("frontDoorQuantity", frontDoor.toIntOrNull() ?: 0)
//                        put("inDoorQuantity", inDoor.toIntOrNull() ?: 0)
//                    }
//                    val mediaType = "application/json; charset=utf-8".toMediaType()
//                    val body = json.toString().toRequestBody(mediaType)
//                    val request = Request.Builder()
//                        .url("${baseUrl}orders/create")
//                        .addHeader("Cookie", "JSESSIONID=$sessionId")
//                        .post(body)
//                        .build()
//                    try {
//                        val response = NetworkClient.client.newCall(request).execute()
//                        withContext(Dispatchers.Main) {
//                            if (response.isSuccessful) {
//                                navController.navigate("order_success_screen")
//                            } else {
//                                val errorMessage = JSONObject(response.body?.string() ?: "{}").getString("message")
//                                Toast.makeText(context, errorMessage, Toast.LENGTH_LONG).show()
//                            }
//                        }
//                    } catch (e: Exception) {
//                        withContext(Dispatchers.Main) {
//                            Toast.makeText(context, "Ошибка: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
//                        }
//                    }
//                }
//            },
//            shape = RoundedCornerShape(30.dp),
//            modifier = Modifier
//                .fillMaxWidth(elementWidthFraction)
//                .navigationBarsPadding()
//                .height(48.dp),
//            colors = ButtonDefaults.buttonColors(containerColor = buttonColor)
//        ) {
//            Text(
//                text = "Подтвердить заказ",
//                fontSize = baseFontSize,
//                color = backgroundCollor
//            )
//        }
//    }
//}
//
//@Composable
//fun InputLabel(text: String, fontSize: androidx.compose.ui.unit.TextUnit) = Text(
//    text = text,
//    color = brownTransparent,
//    fontSize = fontSize,
//    fontWeight = FontWeight.ExtraBold
//)
//
////@Composable
////fun CreateScreen(navController: NavController) {
////    Column(
////        modifier = Modifier
////            .fillMaxSize()
////            .background(backgroundCollor)
////            .padding(16.dp),
////        verticalArrangement = Arrangement.Center,
////        horizontalAlignment = Alignment.CenterHorizontally
////    ) {
////        RectandleCreate(rectangleCollor, navController)
////    }
////}
