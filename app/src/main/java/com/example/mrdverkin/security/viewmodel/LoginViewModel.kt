package com.example.mrdverkin.security.viewmodel

import android.content.Context
import android.widget.Toast
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import com.example.mrdverkin.security.data.AuthRepository
import com.example.mrdverkin.security.ui.LoginEvent
import com.example.mrdverkin.security.ui.LoginUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoginViewModel(
    private val repository: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(LoginUiState())
    val state = _state.asStateFlow()

    fun onEvent(event: LoginEvent, navController: NavController, context: Context) {
        when (event) {
            is LoginEvent.UsernameChanged ->
                _state.update { it.copy(username = event.value) }

            is LoginEvent.PasswordChanged ->
                _state.update { it.copy(password = event.value) }

            is LoginEvent.RememberMeChanged ->
                _state.update { it.copy(rememberMe = event.value) }

            LoginEvent.LoginClicked ->
                login(navController, context)

        }
    }

    private fun login(navController: NavController, context: Context) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            val result = repository.login(
                _state.value.username,
                _state.value.password
            )

            _state.update { it.copy(isLoading = false) }

            result.onSuccess { role ->
                when (role) {
                    "salespeople" -> navController.navigate("seller_home")
                    "administrator" -> navController.navigate("admin_home")
                    "main" -> navController.navigate("main_installer_home")
                    else -> navController.navigate("other_home")
                }
            }.onFailure { throwable ->
                _state.update { state ->
                    state.copy(error = throwable.message)
                }

                Toast.makeText(
                    context,
                    throwable.message ?: "Неизвестная ошибка",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}


class LoginViewModelFactory(
    private val repository: AuthRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LoginViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return LoginViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

