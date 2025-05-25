package com.example.mrdverkin

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.mrdverkin.admin.AdminHome
import com.example.mrdverkin.security.LoginScreen
import com.example.mrdverkin.seller.CreateScreen
import com.example.mrdverkin.seller.HomeScreen
import com.example.mrdverkin.seller.OrderSuccessScreen
import com.example.mrdverkin.seller.OrdersListScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    val context = LocalContext.current
    val sharedPref = context.getSharedPreferences("auth", Context.MODE_PRIVATE)
    val isLoggedIn = sharedPref.getBoolean("isLoggedIn", false)
    val role = sharedPref.getString("role", "") // Получаем роль пользователя
    val startDestination = if (isLoggedIn) {
        // В зависимости от роли выбираем стартовый экран
        when (role) {
            "salespeople" -> "login_screen"
            "administrator" -> "login_screen"  // Добавляем проверку на роль administrator
            else -> "other_home"  // Можно обработать другие роли или случай, если роль не определена
        }
    } else {
        "login_screen"
    }

    NavHost(navController = navController, startDestination = startDestination) {
    composable("login_screen") {
            LoginScreen(navController)
        }
        composable("seller_home") {
            HomeScreen(navController)
        }
        composable("admin_home") {
            AdminHome(navController)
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
        composable("edit_order/{orderId}") { backStackEntry ->
            val orderId = backStackEntry.arguments?.getString("orderId")?.toInt() ?: return@composable
            EditOrderScreen(navController = navController, orderId = orderId)
        }
    }
}


