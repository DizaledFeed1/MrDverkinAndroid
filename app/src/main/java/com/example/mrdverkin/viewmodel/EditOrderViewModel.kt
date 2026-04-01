package com.example.mrdverkin.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mrdverkin.data.OrderRepository
import com.example.mrdverkin.dto.OrderItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class EditOrderViewModel(
    private val repository: OrderRepository,
    private val sessionId: String,
    private val isSeller: Boolean
) : ViewModel() {

    private val _state = MutableStateFlow(EditOrderState())
    val state: StateFlow<EditOrderState> = _state.asStateFlow()

    fun init(orderId: Int) {
        _state.update { it.copy(orderId = orderId, isLoading = true) }
        loadOrder(orderId)
        loadAvailability()
        if (!isSeller) loadInstallers()
    }


    private fun loadAvailability(page: Int = 0, size: Int = 100) {
        viewModelScope.launch {
            repository.getAvailabilityDates(page, size)
                .onSuccess { availabilityPage ->
                    _state.update { it.copy(availabilityPage = availabilityPage) }
                }
                .onFailure { error -> "Ошибка загрузки: ${error.localizedMessage}"
                }
        }
    }

    private fun loadOrder(orderId: Int) {
        viewModelScope.launch {
            repository.getOrderById(orderId, "JSESSIONID=$sessionId")
                .onSuccess { order ->
                    _state.update {
                        it.copy(
                            order = order,
                            fullName = order.fullName,
                            phone = order.phone,
                            address = order.address,
                            dateOrder = order.dateOrder,
                            frontDoorQuantity = order.frontDoorQuantity,
                            inDoorQuantity = order.inDoorQuantity,
                            messageSeller = order.messageSeller,
                            installerName = order.installerName ?: "",
                            messageMainInstaller = order.messageMainInstaller ?: "",
                            isLoading = false
                        )
                    }
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = "Ошибка загрузки: ${error.localizedMessage}"
                        )
                    }
                }
        }
    }

    private fun loadInstallers() {
        viewModelScope.launch {
            repository.getInstallers("JSESSIONID=$sessionId")
                .onSuccess { installers ->
                    _state.update { it.copy(installers = installers) }
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(error = "Ошибка загрузки установщиков: ${error.localizedMessage}")
                    }
                }
        }
    }

    fun onEvent(event: EditOrderEvent) {
        when (event) {
            is EditOrderEvent.OnFullNameChanged -> _state.update { it.copy(fullName = event.value) }
            is EditOrderEvent.OnPhoneChanged -> _state.update {
                it.copy(phone = event.value.filter { char -> char.isDigit() })
            }
            is EditOrderEvent.OnAddressChanged -> _state.update { it.copy(address = event.value) }
            is EditOrderEvent.OnDateOrderChanged -> _state.update { it.copy(dateOrder = event.value) }
            is EditOrderEvent.OnFrontDoorChanged -> _state.update {
                it.copy(frontDoorQuantity = event.value.toIntOrNull() ?: 0)
            }
            is EditOrderEvent.OnInDoorChanged -> _state.update {
                it.copy(inDoorQuantity = event.value.toIntOrNull() ?: 0)
            }
            is EditOrderEvent.OnMessageSellerChanged -> _state.update { it.copy(messageSeller = event.value) }
            is EditOrderEvent.OnInstallerNameChanged -> _state.update { it.copy(installerName = event.value) }
            is EditOrderEvent.OnMessageMainInstallerChanged -> _state.update { it.copy(messageMainInstaller = event.value) }
            EditOrderEvent.LoadAvailability -> loadAvailability() // ✅ Обработка события
            is EditOrderEvent.OnDateOrderChanged -> _state.update { it.copy(dateOrder = event.value) }


            EditOrderEvent.ToggleCalendar -> _state.update { it.copy(showCalendar = !it.showCalendar) }
            EditOrderEvent.ToggleInstallersDropdown -> _state.update { it.copy(installersExpanded = !it.installersExpanded) }

            EditOrderEvent.SubmitOrder -> submitOrder()

            EditOrderEvent.DismissError -> _state.update { it.copy(error = null) }
            EditOrderEvent.ResetSaved -> _state.update { it.copy(isSaved = false) }
        }
    }

    private fun submitOrder() {
        val currentState = _state.value
        if (!currentState.isFormValid) return

        _state.update { it.copy(isLoading = true, error = null) }

        val updatedOrder = OrderItem(
            id = currentState.orderId,
            fullName = currentState.fullName,
            phone = currentState.phone,
            address = currentState.address,
            dateOrder = currentState.dateOrder,
            frontDoorQuantity = currentState.frontDoorQuantity,
            inDoorQuantity = currentState.inDoorQuantity,
            messageSeller = currentState.messageSeller,
            installerName = currentState.installerName,
            messageMainInstaller = currentState.messageMainInstaller,
            nickname = currentState.order?.nickname
        )

        viewModelScope.launch {
            repository.updateOrder(currentState.orderId, updatedOrder, "JSESSIONID=$sessionId")
                .onSuccess {
                    _state.update { it.copy(isLoading = false, isSaved = true) }
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = "Ошибка сохранения: ${error.localizedMessage}"
                        )
                    }
                }
        }
    }
}