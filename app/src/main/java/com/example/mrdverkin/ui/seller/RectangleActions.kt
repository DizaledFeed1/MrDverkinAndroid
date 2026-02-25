package com.example.mrdverkin.ui.seller
import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.rememberNavController

private val buttonColor = Color(0xFFE9E9E9)
private val buttonTextColor = Color(0xFF8B6649)
private val rectangleColor = Color(0xFF8B6649)
private val rectangleTextColor = Color(0xFFE9E9E9)

@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
fun RectangleActions(navController: NavController, modifier: Modifier = Modifier) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .background(color = rectangleColor, shape = RoundedCornerShape(20.dp))
    ) {
        val boxMaxWidth = this@BoxWithConstraints.maxWidth
        val boxMaxHeight = this@BoxWithConstraints.maxHeight

        val horizontalPadding = (boxMaxWidth * 0.05f).coerceIn(16.dp, 32.dp)
        val verticalPadding = (boxMaxHeight * 0.05f).coerceIn(16.dp, 40.dp)
        val buttonMaxWidth = (boxMaxWidth * 0.7f).coerceIn(180.dp, 360.dp)
        val titleFontSize = (boxMaxWidth.value * 0.08f).coerceIn(18f, 28f).sp
        val buttonFontSize = (boxMaxWidth.value * 0.07f).coerceIn(14f, 25f).sp

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = horizontalPadding, vertical = verticalPadding),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = "Действия",
                fontSize = titleFontSize,
                fontWeight = FontWeight.Bold,
                color = rectangleTextColor,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            Button(
                onClick = { navController.navigate("create_order_screen") },
                modifier = Modifier
                    .widthIn(max = buttonMaxWidth)
                    .fillMaxWidth(1f)
                    .height(43.dp),
                colors = ButtonDefaults.buttonColors(containerColor = buttonColor)
            ) {
                Text("Создать заказ",  color = buttonTextColor, fontSize = buttonFontSize)
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = { navController.navigate("list_orders_seller_screen") },
                modifier = Modifier
                    .widthIn(max = buttonMaxWidth)
                    .fillMaxWidth(1f)
                    .height(43.dp),
                colors = ButtonDefaults.buttonColors(containerColor = buttonColor)
            ) {
                Text("Список заказов", color = buttonTextColor ,fontSize = buttonFontSize)
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Preview(name = "Phone", widthDp = 360, heightDp = 640)
@Preview(name = "Fold", widthDp = 280, heightDp = 600)
@Preview(name = "Tablet", widthDp = 800, heightDp = 600)
@Composable
fun PreviewRectangleActions() {
    val navController = rememberNavController()
    RectangleActions(navController = navController)
}


