package com.example.mrdverkin.ui

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavController
import com.example.mrdverkin.R
import com.example.mrdverkin.data.OrderRepositoryImpl
import com.example.mrdverkin.data.SessionPrefs
import com.example.mrdverkin.dto.InstallersDto
import com.example.mrdverkin.ui.components.calendar.CustomCalendar
import com.example.mrdverkin.viewmodel.EditOrderEvent
import com.example.mrdverkin.viewmodel.EditOrderState
import com.example.mrdverkin.viewmodel.EditOrderViewModel

// Цвета
private val backgroundColor = Color(0xFFE9E9E9)
private val brownHeader = Color(0xFF8B6649)

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun EditOrderScreen(
    navController: NavController,
    orderId: Int,
    viewModel: EditOrderViewModel? = null
) {
    val context = LocalContext.current
    val prefs = context.getSharedPreferences("session", Context.MODE_PRIVATE)
    val sessionId = prefs.getString("JSESSIONID", null) ?: ""
    val isSeller = prefs.getString("authority", "") == "ROLE_SELLER"

    val vm = viewModel ?: run {
        androidx.lifecycle.viewmodel.compose.viewModel(
            factory = object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val sessionPrefs = SessionPrefs(context)
                    val repository = OrderRepositoryImpl(context, sessionPrefs)
                    return EditOrderViewModel(repository, sessionId, isSeller) as T
                }
            }
        )
    }

    val state by vm.state.collectAsState()
    val configuration = LocalConfiguration.current
    val isSmallScreen = configuration.screenHeightDp < 600

    LaunchedEffect(orderId) {
        vm.init(orderId)
    }

    LaunchedEffect(state.error) {
        state.error?.let { error ->
            Toast.makeText(context, error, Toast.LENGTH_LONG).show()
            vm.onEvent(EditOrderEvent.DismissError)
        }
    }

    LaunchedEffect(state.isSaved) {
        if (state.isSaved) {
            navController.popBackStack()
            vm.onEvent(EditOrderEvent.ResetSaved)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
            .windowInsetsPadding(WindowInsets.statusBars)
            .navigationBarsPadding()
    ) {
        // Кнопка "Назад" сверху
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            contentAlignment = Alignment.TopStart
        ) {
            BackButton(
                onClick = { navController.popBackStack() },
                isSmallScreen = isSmallScreen
            )
        }

        // Форма по центру
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    top = if (isSmallScreen) 50.dp else 70.dp,
                    bottom = if (isSmallScreen) 70.dp else 16.dp,
                    start = 16.dp,
                    end = 16.dp
                )
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = brownHeader,
                shape = MaterialTheme.shapes.large,
                tonalElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.Top
                ) {
                    Text(
                        text = "Редактировать заказ",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = backgroundColor,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    EditOrderForm(
                        state = state,
                        isSeller = isSeller,
                        onEvent = vm::onEvent,
                        onCalendarClick = { vm.onEvent(EditOrderEvent.ToggleCalendar) },
                        onInstallerSelected = { installer ->
                            vm.onEvent(EditOrderEvent.OnInstallerNameChanged(installer.fullName))
                            vm.onEvent(EditOrderEvent.ToggleInstallersDropdown)
                        }
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Кнопка сохранения
                    Button(
                        onClick = { vm.onEvent(EditOrderEvent.SubmitOrder) },
                        enabled = state.isFormValid && !state.isLoading,
                        shape = RoundedCornerShape(30.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = backgroundColor,
                            disabledContainerColor = backgroundColor.copy(alpha = 0.5f),
                            contentColor = brownHeader,
                            disabledContentColor = brownHeader.copy(alpha = 0.5f)
                        )
                    ) {
                        if (state.isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = brownHeader,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("Сохранить", fontSize = 16.sp, color = brownHeader)
                        }
                    }
                }
            }
        }

        // Нижняя кнопка для маленьких экранов
        if (isSmallScreen) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                FloatingActionButton(
                    onClick = { navController.popBackStack() },
                    shape = CircleShape,
                    containerColor = brownHeader,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.revert),
                        tint = Color.White,
                        contentDescription = "Назад"
                    )
                }
            }
        }
    }

    // Модальное окно календаря
    if (state.showCalendar) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.5f))
                .clickable(
                    onClick = { vm.onEvent(EditOrderEvent.ToggleCalendar) },
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ),
            contentAlignment = Alignment.Center
        ) {
            // ✅ Добавляем CustomCalendar
            CustomCalendar(
                availabilityList = state.availabilityDates,
                onDateSelected = { selectedDate ->
                    vm.onEvent(EditOrderEvent.OnDateOrderChanged(selectedDate))
                    vm.onEvent(EditOrderEvent.ToggleCalendar)
                },
                modifier = Modifier
                    .fillMaxWidth(0.95f)
                    .wrapContentHeight()
            )
        }
    }

    // Глобальный индикатор загрузки
    if (state.isLoading) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.3f)),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = brownHeader)
        }
    }
}

// 🔽 Кнопка "Назад"
@Composable
private fun BackButton(
    onClick: () -> Unit,
    isSmallScreen: Boolean,
    modifier: Modifier = Modifier
) {
    if (isSmallScreen) {
        IconButton(
            onClick = onClick,
            modifier = modifier.size(40.dp)
        ) {
            Icon(
                painter = painterResource(id = R.drawable.revert),
                tint = Color.White,
                contentDescription = "Назад",
                modifier = Modifier.size(24.dp)
            )
        }
    } else {
        FloatingActionButton(
            onClick = onClick,
            shape = CircleShape,
            containerColor = brownHeader,
            modifier = modifier.size(48.dp)
        ) {
            Icon(
                painter = painterResource(id = R.drawable.revert),
                tint = Color.White,
                contentDescription = "Назад"
            )
        }
    }
}

// 🔽 Reusable компонент поля ввода
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InputField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    fontSize: TextUnit = 14.sp,
    keyboardType: KeyboardType = KeyboardType.Text,
    readOnly: Boolean = false,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
    trailingIcon: @Composable (() -> Unit)? = null
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontSize = fontSize) },
        readOnly = readOnly,
        enabled = enabled,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        modifier = modifier
            .background(backgroundColor, RoundedCornerShape(30.dp)),
        trailingIcon = trailingIcon,
        colors = TextFieldDefaults.colors(
            // 📝 ЦВЕТ ВВЕДЁННОГО ТЕКСТА — всегда чёрный
            focusedTextColor = Color.Black,
            unfocusedTextColor = Color.Black,
            disabledTextColor = Color.Black.copy(alpha = 0.4f),

            // 🏷️ ЦВЕТ ЛЕЙБЛА (подписи) — brownHeader
            focusedLabelColor = brownHeader,
            unfocusedLabelColor = brownHeader,
            disabledLabelColor = brownHeader.copy(alpha = 0.4f),

            // Фон
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
            disabledContainerColor = Color.Transparent,

            // Курсор
            cursorColor = brownHeader,

            // Убираем индикаторы
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            disabledIndicatorColor = Color.Transparent
        )
    )
}
// 🔽 Заголовок секции
@Composable
fun SectionTitle(text: String) {
    Text(
        text = text,
        fontSize = 16.sp,
        fontWeight = FontWeight.SemiBold,
        color = backgroundColor,
        modifier = Modifier.padding(bottom = 12.dp, start = 4.dp)
    )
}

// 🔽 Форма редактирования заказа
@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun EditOrderForm(
    state: EditOrderState,
    isSeller: Boolean,
    onEvent: (EditOrderEvent) -> Unit,
    onCalendarClick: () -> Unit,
    onInstallerSelected: (InstallersDto) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        // Данные заказчика
        SectionTitle("Данные заказчика")

        InputField(
            value = state.fullName,
            onValueChange = { onEvent(EditOrderEvent.OnFullNameChanged(it)) },
            label = "ФИО",
            fontSize = 13.sp,
            enabled = isSeller,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
        )

        InputField(
            value = state.address,
            onValueChange = { onEvent(EditOrderEvent.OnAddressChanged(it)) },
            label = "Адрес",
            fontSize = 13.sp,
            enabled = isSeller,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
        )

        InputField(
            value = state.phone,
            onValueChange = { onEvent(EditOrderEvent.OnPhoneChanged(it)) },
            label = "Телефон",
            fontSize = 13.sp,
            keyboardType = KeyboardType.Phone,
            enabled = isSeller,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
        )

        InputField(
            value = state.messageSeller,
            onValueChange = { onEvent(EditOrderEvent.OnMessageSellerChanged(it)) },
            label = "Комментарий продавца",
            fontSize = 13.sp,
            enabled = isSeller,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        )

        // Данные доставки
        SectionTitle("Данные доставки")

        InputField(
            value = state.dateOrder,
            onValueChange = {},
            label = "Дата доставки",
            fontSize = 13.sp,
            readOnly = true,
            enabled = isSeller,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            trailingIcon = {
                IconButton(onClick = onCalendarClick, enabled = isSeller) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_calendar),
                        contentDescription = "Calendar",
                        colorFilter = ColorFilter.tint(brownHeader),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        )

        // Количество дверей
        SectionTitle("Количество дверей")

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            InputField(
                value = state.frontDoorQuantity.toString(),
                onValueChange = { onEvent(EditOrderEvent.OnFrontDoorChanged(it)) },
                label = "Входные",
                fontSize = 13.sp,
                keyboardType = KeyboardType.Number,
                enabled = isSeller,
                modifier = Modifier.weight(1f)
            )

            InputField(
                value = state.inDoorQuantity.toString(),
                onValueChange = { onEvent(EditOrderEvent.OnInDoorChanged(it)) },
                label = "Межкомнатные",
                fontSize = 13.sp,
                keyboardType = KeyboardType.Number,
                enabled = isSeller,
                modifier = Modifier.weight(1f)
            )
        }

        // Для установщиков
        if (!isSeller) {
            SectionTitle("Данные установщика")

            ExposedDropdownMenuBox(
                expanded = state.installersExpanded,
                onExpandedChange = { onEvent(EditOrderEvent.ToggleInstallersDropdown) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            ) {
                OutlinedTextField(
                    value = state.installerName,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Установщик", fontSize = 13.sp) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = state.installersExpanded) },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = backgroundColor,
                        unfocusedContainerColor = backgroundColor,
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black.copy(alpha = 0.9f),
                        focusedLabelColor = brownHeader,
                        unfocusedLabelColor = brownHeader.copy(alpha = 0.7f),
                        focusedBorderColor = brownHeader,
                        unfocusedBorderColor = brownHeader.copy(alpha = 0.5f),
                        cursorColor = brownHeader
                    )
                )
                ExposedDropdownMenu(
                    expanded = state.installersExpanded,
                    onDismissRequest = { onEvent(EditOrderEvent.ToggleInstallersDropdown) }
                ) {
                    state.installers.forEach { installer ->
                        DropdownMenuItem(
                            text = { Text(installer.fullName) },
                            onClick = { onInstallerSelected(installer) }
                        )
                    }
                }
            }

            InputField(
                value = state.messageMainInstaller,
                onValueChange = { onEvent(EditOrderEvent.OnMessageMainInstallerChanged(it)) },
                label = "Комментарий установщика",
                fontSize = 13.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            )
        }
    }
}

// 🔽 Превью
@Preview(name = "Phone", widthDp = 360, heightDp = 640)
@Preview(name = "Fold", widthDp = 280, heightDp = 600)
@Preview(name = "Tablet", widthDp = 800, heightDp = 600)
@Composable
private fun EditOrderScreenPreview() {
    MaterialTheme {
        EditOrderScreen(
            navController = androidx.navigation.compose.rememberNavController(),
            orderId = 123
        )
    }
}