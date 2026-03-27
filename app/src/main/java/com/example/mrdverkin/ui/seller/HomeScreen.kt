package com.example.mrdverkin.ui.seller

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.mrdverkin.data.AuthRepository
import com.example.mrdverkin.ui.LogoutNavItem
import com.example.mrdverkin.viewmodel.LogoutViewModel

private val backgroundColor1 = Color(0xFFE9E9E9)

@Composable
fun HomeScreen(navController: NavController, logoutViewModel: LogoutViewModel? = null) {

    val vm = logoutViewModel ?: run {
        val context = LocalContext.current
        viewModel(
            factory = object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return LogoutViewModel(AuthRepository(context)) as T
                }
            }
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundColor1),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            RectangleActions(navController = navController)
        }

        LogoutNavItem(
            navController = navController,
            viewModel = vm,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(top = 20.dp, end = 16.dp)
        )
    }
}

@Preview(name = "Phone", widthDp = 360, heightDp = 640)
@Preview(name = "Fold", widthDp = 280, heightDp = 600)
@Preview(name = "Tablet", widthDp = 800, heightDp = 600)
@Composable
fun PreviewHomeScreen() {
    val navController = rememberNavController()
    HomeScreen(navController = navController)
}
