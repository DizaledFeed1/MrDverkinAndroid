package com.example.mrdverkin.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.mrdverkin.viewmodel.LogoutEvent
import com.example.mrdverkin.viewmodel.LogoutViewModel
import androidx.compose.runtime.getValue
import androidx.compose.ui.draw.clip
import com.example.mrdverkin.R
import androidx.compose.ui.res.painterResource


@Composable
fun LogoutNavItem(
    navController: NavController,
    modifier: Modifier = Modifier,
    viewModel: LogoutViewModel,
    backgroundColor: Color = Color(0xFF8B6649),
    iconColor: Color = Color.White,
    size: Int = 50
) {
    val context = LocalContext.current
    val uiState by viewModel.state.collectAsState()

    Box(
        modifier = modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(backgroundColor)
            .clickable(enabled = !uiState.isLoading) {
                viewModel.onEvent(
                    LogoutEvent.LogoutClicked,
                    context = context,
                    onLogoutSuccess = {
                        navController.navigate("login_screen") {
                            popUpTo(0) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        // Иконка выхода
        if (!uiState.isLoading) {
            Icon(
                painter = painterResource(id = R.drawable.logout),
                contentDescription = "Выход",
                tint = iconColor,
                modifier = Modifier.size((size * 0.5).dp) // Иконка = 50% от размера кнопки
            )
        }

        // Индикатор загрузки (поверх иконки)
        if (uiState.isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size((size * 0.6).dp),
                color = iconColor,
                strokeWidth = 2.dp
            )
        }
    }
}