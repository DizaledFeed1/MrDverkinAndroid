package com.example.mrdverkin.ui.seller

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavController
import com.example.mrdverkin.R
import com.example.mrdverkin.components.OrderFormContent
import com.example.mrdverkin.data.OrderRepositoryImpl
import com.example.mrdverkin.data.SessionPrefs
import com.example.mrdverkin.ui.components.calendar.CustomCalendar
import com.example.mrdverkin.ui.theme.*
import com.example.mrdverkin.viewmodel.OrderCreateViewModel
import com.example.mrdverkin.viewmodel.OrderCreateEvent

@Composable
fun CreateScreen(
    navController: NavController,
    viewModel: OrderCreateViewModel? = null
) {
    val context = LocalContext.current
    val vm = viewModel ?: run {
        androidx.lifecycle.viewmodel.compose.viewModel(
            factory = object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val sessionPrefs = SessionPrefs(context)
                    val repository = OrderRepositoryImpl(context, sessionPrefs)
                    return OrderCreateViewModel(repository) as T
                }
            }
        )
    }

    val state by vm.state.collectAsState()
    val configuration = LocalConfiguration.current
    val isSmallScreen = configuration.screenHeightDp < 600

    // Обработка побочных эффектов
    LaunchedEffect(state.error) {
        state.error?.let { error ->
            Toast.makeText(context, error, Toast.LENGTH_LONG).show()
            vm.onEvent(OrderCreateEvent.DismissError)
        }
    }

    LaunchedEffect(state.isOrderCreated) {
        if (state.isOrderCreated) {
            navController.navigate("order_success_screen") {
                popUpTo("create_screen") { inclusive = true }
            }
            vm.onEvent(OrderCreateEvent.ResetOrderCreated)
        }
    }

    var showCalendar by remember { mutableStateOf(false) }

    // 🔽 Корневой Box
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
            .windowInsetsPadding(WindowInsets.statusBars)
            .navigationBarsPadding()
    ) {
        // 🔽 Слой для кнопки "Назад" (сверху)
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

        // 🔽 Слой для формы (по центру, с отступами) — ИСПРАВЛЕНО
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
                color = HeaderColor,
                shape = MaterialTheme.shapes.large,
                tonalElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.Top
                ) {
                    OrderFormContent(
                        state = state,
                        onEvent = vm::onEvent,
                        onCalendarClick = { showCalendar = true }
                    )
                }
            }
        }

        // 🔽 Слой для нижней кнопки (только для маленьких экранов)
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
                    containerColor = HeaderColor,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.revert),
                        tint = textColor,
                        contentDescription = "Назад"
                    )
                }
            }
        }
    }

    // 🔽 Календарь в модальном окне
    if (showCalendar) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.5f))
                .clickable(
                    onClick = { showCalendar = false },
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ),
            contentAlignment = Alignment.Center
        ) {
            CustomCalendar(
                availabilityList = state.availabilityDates,
                onDateSelected = { selectedDate ->
                    vm.onEvent(OrderCreateEvent.OnDateOrderChanged(selectedDate))
                    showCalendar = false
                },
                modifier = Modifier
                    .fillMaxWidth(0.95f)
                    .wrapContentHeight()
            )
        }
    }

    // Глобальный индикатор загрузки
    if (state.isLoading && !state.isFormValid) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.3f)),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = BrownPrimary)
        }
    }
}

// 🔽 Вынесенная адаптивная кнопка "Назад"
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
                tint = textColor,
                contentDescription = "Назад",
                modifier = Modifier.size(24.dp)
            )
        }
    } else {
        FloatingActionButton(
            onClick = onClick,
            shape = CircleShape,
            containerColor = HeaderColor,
            modifier = modifier.size(48.dp)
        ) {
            Icon(
                painter = painterResource(id = R.drawable.revert),
                tint = textColor,
                contentDescription = "Назад"
            )
        }
    }
}

@Preview(name = "Phone", widthDp = 360, heightDp = 640)
@Preview(name = "Fold", widthDp = 280, heightDp = 600)
@Preview(name = "Tablet", widthDp = 800, heightDp = 600)
@Composable
private fun CreateScreenPreview() {
    MrDverkinTheme {
        CreateScreen(navController = androidx.navigation.compose.rememberNavController())
    }
}