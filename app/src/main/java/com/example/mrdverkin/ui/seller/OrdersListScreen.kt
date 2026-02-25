package com.example.mrdverkin.ui.seller

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.mrdverkin.dto.OrderItem
import com.example.mrdverkin.seller.InfoRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.mrdverkin.R
import com.example.mrdverkin.ui.theme.MrDverkinTheme
import com.example.mrdverkin.viewmodel.OrdersListViewModel

val HeaderColor = Color(0xFF8B6649)
val backgroundColor = Color(0xFFE9E9E9)
val textColor = Color(0xFFE7E6E6)


// Основной экран (для навигации)
@Composable
fun OrdersListScreen(
    navController: NavController,
    viewModel: OrdersListViewModel
) {
    val state = viewModel.state
    val context = LocalContext.current

    LaunchedEffect(state.error) {
        state.error?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
        }
    }

    OrdersListContent(
        state = state,
        onNavigateBack = { navController.popBackStack() },
        onEditOrder = { navController.navigate("edit_order/$it") },
        onDeleteOrder = viewModel::deleteOrder
    )
}

@Composable
fun OrdersListContent(
    state: OrdersListState,
    onNavigateBack: () -> Unit,
    onEditOrder: (Int) -> Unit,
    onDeleteOrder: (Int) -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()
        .background(backgroundColor)
        .statusBarsPadding()) {
        // Кнопка "Назад"
        FloatingActionButton(
            onClick = onNavigateBack,
            shape = CircleShape,
            containerColor = HeaderColor,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(16.dp)
                .size(48.dp)
        ) {
            Icon(
                painter = painterResource(id = R.drawable.revert),
                tint = textColor,
                contentDescription = "Назад"
            )
        }

        // Список заказов
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 72.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(
                start = 0.dp,
                end = 0.dp,
                bottom = 16.dp
            )
        ) {
            items(state.orders, key = { it.id }) { order ->
                OrderCard(
                    order = order,
                    onEdit = onEditOrder,
                    onDelete = onDeleteOrder
                )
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
    var showConfirmDialog by remember { mutableStateOf(false) }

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
                    .background(HeaderColor, RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp)),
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
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                        fontSize = 16.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        order.messageSeller,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.primary,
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
                colors = ButtonDefaults.buttonColors(containerColor = HeaderColor),
                shape = RoundedCornerShape(bottomStart = 0.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                Text("Изменить", color = Color.White)
            }

            if (showConfirmDialog) {
                DeleteConfirmDialog(
                    onConfirm = {
                        showConfirmDialog = false
                        onDelete(order.id)
                    },
                    onDismiss = { showConfirmDialog = false }
                )
            }


            Button(
                onClick = { showConfirmDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = HeaderColor),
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

@Composable
fun DeleteConfirmDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Подтверждение удаления") },
        text = { Text("Вы уверены, что хотите удалить этот заказ?") },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Удалить", color = Color.Red)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена")
            }
        }
    )
}

@Preview(name = "Phone", widthDp = 360, heightDp = 640)
@Preview(name = "Fold", widthDp = 280, heightDp = 600)
@Preview(name = "Tablet", widthDp = 800, heightDp = 600)
@Composable
fun OrdersListScreenPreview() {
    MrDverkinTheme {
        OrdersListContent(
            state = OrdersListState(
                orders = listOf(
                    OrderItem(
                        id = 1,
                        address = "ул. Ленина, д. 10",
                        fullName = "Иван Иванов",
                        phone = "+79991234567",
                        dateOrder = "2026-02-07",
                        frontDoorQuantity = 1,
                        inDoorQuantity = 2,
                        installerName = "Петр Петров",
                        messageSeller = "Установить до 18:00",
                        nickname = ""
                    ),
                    OrderItem(
                        id = 2,
                        address = "пр. Мира, д. 5",
                        fullName = "Анна Сидорова",
                        phone = "+79009876543",
                        dateOrder = "2026-02-06",
                        frontDoorQuantity = 0,
                        inDoorQuantity = 3,
                        installerName = null,
                        messageSeller = "Замерить проёмы",
                        nickname = ""
                    )
                ),
                isLoading = false,
                error = null,
                page = 0,
                totalPages = 1
            ),
            onNavigateBack = {},
            onEditOrder = {},
            onDeleteOrder = {}
        )
    }
}