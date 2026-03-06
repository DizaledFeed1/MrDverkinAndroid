package com.example.mrdverkin.viewmodel

import android.content.Context
import android.widget.Toast
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.mrdverkin.data.AuthRepository
import com.example.mrdverkin.security.ApiException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException

sealed interface LogoutEvent {
    data object LogoutClicked : LogoutEvent
}

data class LogoutUiState(
    val isLoading: Boolean = false,
    val error: String? = null
)

class LogoutViewModel(
    private val repository: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(LogoutUiState())
    val state = _state.asStateFlow()

    fun onEvent(event: LogoutEvent, context: Context, onLogoutSuccess: () -> Unit) {
        when (event) {
            LogoutEvent.LogoutClicked -> logout(context, onLogoutSuccess)
        }
    }

    private fun logout(context: Context, onLogoutSuccess: () -> Unit) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            repository.logout()
                .onSuccess {
                    onLogoutSuccess()
                }
                .onFailure { throwable ->
                    val errorMessage = when (throwable) {
                        is ApiException -> when (throwable.code) {
                            401 -> "Сессия уже завершена"
                            else -> "Ошибка выхода: ${throwable.code}"
                        }
                        is IOException -> "Проверьте интернет-соединение"
                        else -> "Неизвестная ошибка"
                    }
                    Toast.makeText(context, errorMessage, Toast.LENGTH_SHORT).show()
                    _state.update { it.copy(error = errorMessage, isLoading = false) }
                }
        }
    }
}

class LogoutViewModelFactory(
    private val repository: AuthRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LogoutViewModel::class.java)) {
            return LogoutViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}