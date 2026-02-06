package com.example.mrdverkin.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import com.example.mrdverkin.security.ApiException
import com.example.mrdverkin.data.AuthRepository
import com.example.mrdverkin.ui.LoginEvent
import com.example.mrdverkin.ui.LoginUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException

class LoginViewModel(
    private val repository: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(LoginUiState())
    val state = _state.asStateFlow()

    fun onEvent(event: LoginEvent, navController: NavController) {
        when (event) {
            is LoginEvent.UsernameChanged ->
                _state.update { it.copy(
                    username = event.value,
                    usernameError = false) }

            is LoginEvent.PasswordChanged ->
                _state.update { it.copy(
                    password = event.value,
                    passwordError = false) }

            is LoginEvent.RememberMeChanged ->
                _state.update { it.copy(rememberMe = event.value) }

            LoginEvent.LoginClicked -> {
                val currentState = _state.value
                val usernameEmpty = currentState.username.isBlank()
                val passwordEmpty = currentState.password.isBlank()

                if (usernameEmpty || passwordEmpty) {
                    _state.update {
                        it.copy(
                            usernameError = usernameEmpty,
                            passwordError = passwordEmpty
                        )
                    }
                    return
                }
                login(navController)
            }

        }
    }

    private fun login(navController: NavController) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            val result = repository.login(
                _state.value.username,
                _state.value.password,
                _state.value.rememberMe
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
                val errorMessage = when (throwable) {
                    is ApiException -> when (throwable.code) {
                        401 -> "Неверный логин или пароль"
                        else -> "Неизвестная ошибка, повторите попытку позж"
                    }
                    is IOException -> "Проверьте интернет-соединение"
                    else -> "Неизвестная ошибка"
                }

                _state.update {
                    it.copy(error = errorMessage)
                }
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

