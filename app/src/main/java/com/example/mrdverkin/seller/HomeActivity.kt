package com.example.mrdverkin.seller

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.mrdverkin.ui.theme.Header
import com.example.mrdverkin.ui.theme.HeaderDown
import com.example.mrdverkin.ui.theme.HeaderNavItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody

private val BrownHeader = Color(0xFF4E3629)
private val buttonColor = Color(0xFF4E3629)
private val backgroundCollor = Color(0xFFE9D6C7)
private val rectangleCollor = Color(0xFFE0E5EC)


class HomeActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
//            HomeScreen()
        }
    }
}

@Composable
fun Rectandle(color: Color, navController: NavController) {
    val navController = navController
    Box(
        modifier = Modifier
            .width(300.dp)
            .height(240.dp)
            .background(
                color = color,
                shape = RoundedCornerShape(0.dp)
            )
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),              // Модификатор размера
//            verticalArrangement = Arrangement.Center,       // Центр по вертикали
            horizontalAlignment = Alignment.CenterHorizontally // Центр по горизонтали
        ) {
            Text(
                text = "Действия",
                style = TextStyle(
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                ),
                modifier = Modifier.padding(bottom = 22.dp)
            )

            Button(
                onClick = { navController.navigate("create_order_screen") },
                modifier = Modifier
                    .width(200.dp)
                    .height(60.dp),
                colors = ButtonDefaults.buttonColors(containerColor = buttonColor)
            ) {
                Text("Создать заказ")
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = { navController.navigate("list_orders_seller_screen") },
                modifier = Modifier
                    .width(200.dp)
                    .height(60.dp),
                colors = ButtonDefaults.buttonColors(containerColor = buttonColor)
            ) {
                Text("Список заказов")
            }
        }
    }
}


@Preview(showBackground = true)
@Composable
fun PreviewHomeScreen() {
//    HomeScreen()
}

@Composable
fun HomeScreen(navController: NavController) {
    val sellerNavItems = listOf(
        HeaderNavItem("Создать заказ", "create_order_screen"),
        HeaderNavItem("Список заказов", "list_orders_seller_screen")
    )
    Column(modifier = Modifier.fillMaxSize()) {
        // 1) Сначала Header
        Header(navController = navController, navItems = sellerNavItems)

        // 2) А контент и фон только в оставшейся области
        Column(
            modifier = Modifier
                .weight(1f)                    // займёт всё свободное место
                .fillMaxWidth()
                .background(backgroundCollor), // фон — только этой части
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Rectandle(rectangleCollor, navController)
        }
        HeaderDown(color = BrownHeader)
    }
}