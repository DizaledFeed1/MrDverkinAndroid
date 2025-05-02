package com.example.mrdverkin.seller

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController

private val backgroundCollor = Color(0xFFE9D6C7)

@Preview(showBackground = true)
@Composable
fun OrderSuccessScreenPreview() {
    val navController = rememberNavController()
    OrderSuccessScreen(navController)
}


@Composable
fun OrderSuccessScreen(navController: NavController) {
    val visible = remember { mutableStateOf(true) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundCollor) // Цвет фона body
            .padding(50.dp),
        contentAlignment = Alignment.Center
    ) {
        AnimatedVisibility(
            visible = visible.value,
            enter = fadeIn(animationSpec = tween(1000)) + slideInVertically(
                initialOffsetY = { -20 }
            )
        )
        {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Анимированная иконка (галочка)
                val infiniteTransition = rememberInfiniteTransition()
                val offsetY by infiniteTransition.animateFloat(
                    initialValue = 0f,
                    targetValue = -10f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(durationMillis = 1500, easing = LinearEasing),
                        repeatMode = RepeatMode.Reverse
                    )
                )

                Text(
                    text = "✓",
                    fontSize = 50.sp,
                    color = Color(0xFF4E3629),
                    modifier = Modifier.offset(y = offsetY.dp)
                )

                Spacer(modifier = Modifier.height(15.dp))

                Text(
                    text = "Заказ успешно сохранён!",
                    fontSize = 24.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = { navController.navigate("seller_home") },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4E3629)),
                    shape = RoundedCornerShape(5.dp)
                ) {
                    Text("Вернуться на главную", color = Color.White)
                }
            }
        }
    }
}
