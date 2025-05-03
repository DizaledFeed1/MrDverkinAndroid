package com.example.mrdverkin

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.mrdverkin.security.LoginScreen
import com.example.mrdverkin.seller.CreateScreen
import com.example.mrdverkin.seller.HomeScreen
import com.example.mrdverkin.seller.OrderSuccessScreen
import com.example.mrdverkin.seller.OrdersListScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "login_screen") {
        composable("login_screen") {
            LoginScreen(navController)
        }
        composable("seller_home") {
            HomeScreen(navController)
        }
        composable ("create_order_screen"){
            CreateScreen(navController)
        }
        composable ("order_success_screen"){
            OrderSuccessScreen(navController)
        }
        composable ("list_orders_seller_screen"){
            OrdersListScreen(navController)
        }
    }
}

//@Composable
//fun HomeScreen() {
//    Box(modifier = Modifier.fillMaxSize()) {
//        Text(
//            text = "Главная страница",
//            modifier = Modifier.align(Alignment.Center)
//        )
//    }
//}
