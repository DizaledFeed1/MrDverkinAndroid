package com.example.mrdverkin

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.mrdverkin.security.LoginScreen
import com.example.mrdverkin.seller.CreateScreen
import com.example.mrdverkin.seller.HomeScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "login_screen") {
        composable("login_screen") {
            LoginScreen(navController)
        }
        composable("home_screen") {
            HomeScreen(navController)
        }
        composable ("create_order_screen"){
            CreateScreen(navController)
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
