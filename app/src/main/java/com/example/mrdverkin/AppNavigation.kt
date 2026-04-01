package com.example.mrdverkin

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.mrdverkin.admin.AdminHome
import com.example.mrdverkin.seller.OrderSuccessScreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.example.mrdverkin.mainInstaller.AddInstallerScreen
import com.example.mrdverkin.mainInstaller.EditInstallerScreen
import com.example.mrdverkin.mainInstaller.ListInstallers
import com.example.mrdverkin.mainInstaller.MainInstallerHome
import com.example.mrdverkin.mainInstaller.OrdersListMainScreen
import com.example.mrdverkin.data.AuthRepository
import com.example.mrdverkin.data.OrderRepositoryImpl
import com.example.mrdverkin.data.SessionPrefs
import com.example.mrdverkin.ui.EditOrderScreen
import com.example.mrdverkin.ui.LoginScreen
import com.example.mrdverkin.ui.seller.CreateScreen
import com.example.mrdverkin.ui.seller.HomeScreen
import com.example.mrdverkin.ui.seller.OrdersListScreen
import com.example.mrdverkin.viewmodel.LoginViewModel
import com.example.mrdverkin.viewmodel.LoginViewModelFactory
import com.example.mrdverkin.ui.theme.SplashScreen
import com.example.mrdverkin.viewmodel.LogoutViewModel
import com.example.mrdverkin.viewmodel.OrdersListViewModel
import com.example.mrdverkin.viewmodel.OrdersListViewModelFactory


@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val context = LocalContext.current


    // State для хранения результата проверки авторизации
    var isLoading by remember { mutableStateOf(true) }
    var isLoggedIn by remember { mutableStateOf(false) }
    var role by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        // Здесь делаем асинхронный GET запрос к серверу
        val prefs = context.getSharedPreferences("session", Context.MODE_PRIVATE)
        val sessionId = prefs.getString("JSESSIONID", null)

        if (sessionId == null) {
            // Если сессии нет — не залогинен
            isLoggedIn = false
            isLoading = false
            return@LaunchedEffect
        }
        val baseUrl = BuildConfig.BASE_URL


        val client = OkHttpClient()
        val request = Request.Builder()
            .url("${baseUrl}check-session")
            .addHeader("Cookie", "JSESSIONID=$sessionId")
            .get()
            .build()

        try {
            val response = withContext(Dispatchers.IO) {
                client.newCall(request).execute()
            }
            if (response.isSuccessful) {
                val bodyString = response.body?.string()
                if (bodyString != null) {
                    val json = org.json.JSONObject(bodyString)
                    val loggedInFromServer = json.getBoolean("loggedIn")
                    val roleFromServer = json.getString("role")

                    isLoggedIn = loggedInFromServer
                    role = when (roleFromServer) {
                        "administrator" -> "administrator"
                        "salespeople" -> "salespeople"
                        "main" -> "main"
                        else -> ""
                    }
                }
            } else {
                isLoggedIn = false
            }
        } catch (e: Exception) {
            isLoggedIn = false
        }
        isLoading = false
    }

    if (isLoading) {
        SplashScreen()
    } else {
        val startDestination = if (isLoggedIn) {
            when (role) {
                "salespeople" -> "seller_home"
                "administrator" -> "admin_home"
                "main" -> "main_installer_home"
                else -> "login_screen"
            }
        } else {
            "login_screen"
        }

        NavHost(navController = navController, startDestination = startDestination) {
            composable("login_screen") {
                val context = LocalContext.current

                val viewModel: LoginViewModel = viewModel(
                    factory = LoginViewModelFactory(
                        AuthRepository(context)
                    )
                )
                LoginScreen(
                    navController = navController,
                    viewModel = viewModel
                )
            }

            composable("seller_home") {
                val context = LocalContext.current

                val logoutViewModel: LogoutViewModel = viewModel(
                    factory = object : ViewModelProvider.Factory {
                        @Suppress("UNCHECKED_CAST")
                        override fun <T : ViewModel> create(modelClass: Class<T>): T {
                            return LogoutViewModel(AuthRepository(context)) as T
                        }
                    }
                )

                HomeScreen(
                    navController = navController,
                    logoutViewModel = logoutViewModel
                )
            }
            composable("admin_home") { AdminHome(navController) }
            composable("main_installer_home"){ MainInstallerHome(navController) }
            composable("create_order_screen") { CreateScreen(navController) }
            composable("order_success_screen") { OrderSuccessScreen(navController) }
            composable("list_orders_seller_screen") {
                val context = LocalContext.current

                val viewModel: OrdersListViewModel = viewModel(
                    factory = OrdersListViewModelFactory(OrderRepositoryImpl(context,sessionPrefs = SessionPrefs(context) ))
                    )
                OrdersListScreen(navController, viewModel)

            }
            composable("list_orders_main_screen") { OrdersListMainScreen(navController) }
            composable("edit_order/{orderId}") { backStackEntry ->
                val orderId = backStackEntry.arguments?.getString("orderId")?.toInt() ?: return@composable
                EditOrderScreen(navController = navController, orderId = orderId)
            }
            composable("list_installers_screen") { ListInstallers(navController) }
            composable("add_installer_screen") {
                AddInstallerScreen(
                    onBack = {
                        navController.popBackStack()
                    }
                )
            }
            composable(
                route = "edit_installer_screen/{id}/{fullName}/{phone}",
                arguments = listOf(
                    navArgument("id") { type = NavType.IntType },
                    navArgument("fullName") { type = NavType.StringType },
                    navArgument("phone") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getInt("id") ?: 0
                val fullName = backStackEntry.arguments?.getString("fullName") ?: ""
                val phone = backStackEntry.arguments?.getString("phone") ?: ""

                EditInstallerScreen(id, fullName, phone, onBack = { navController.popBackStack() })
            }

        }
    }
}