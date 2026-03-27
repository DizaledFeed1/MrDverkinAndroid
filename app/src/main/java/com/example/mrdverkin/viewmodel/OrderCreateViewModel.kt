package com.example.mrdverkin.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mrdverkin.data.OrderRepository
import com.example.mrdverkin.dto.AvailabilityDate
import com.example.mrdverkin.dto.AvailabilityPage  // ← Импортируйте новый класс
import com.example.mrdverkin.dto.OrderCreateRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OrderCreateState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val availabilityPage: AvailabilityPage? = null,  // ✅ Новый тип
    val isOrderCreated: Boolean = false,
    val fullName: String = "",
    val address: String = "",
    val phone: String = "",
    val comment: String = "",
    val dateOrder: String = "",
    val frontDoorQuantity: String = "",
    val inDoorQuantity: String = ""
) {
    val availabilityDates: List<AvailabilityDate>
        get() = availabilityPage?.content ?: emptyList()

    val isFormValid: Boolean
        get() = fullName.isNotBlank() &&
                address.isNotBlank() &&
                phone.isNotBlank() &&
                dateOrder.isNotBlank() &&
                frontDoorQuantity.toIntOrNull() != null &&
                inDoorQuantity.toIntOrNull() != null
}

sealed class OrderCreateEvent {
    data class OnFullNameChanged(val value: String) : OrderCreateEvent()
    data class OnAddressChanged(val value: String) : OrderCreateEvent()
    data class OnPhoneChanged(val value: String) : OrderCreateEvent()
    data class OnCommentChanged(val value: String) : OrderCreateEvent()
    data class OnDateOrderChanged(val value: String) : OrderCreateEvent()
    data class OnFrontDoorChanged(val value: String) : OrderCreateEvent()
    data class OnInDoorChanged(val value: String) : OrderCreateEvent()

    object LoadAvailability : OrderCreateEvent()
    object SubmitOrder : OrderCreateEvent()
    object DismissError : OrderCreateEvent()
    object ResetOrderCreated : OrderCreateEvent()
}

class OrderCreateViewModel(
    private val repository: OrderRepository
) : ViewModel() {

    private val _state = MutableStateFlow(OrderCreateState())
    val state: StateFlow<OrderCreateState> = _state.asStateFlow()

    init {
        onEvent(OrderCreateEvent.LoadAvailability)
    }

    fun onEvent(event: OrderCreateEvent) {
        when (event) {
            is OrderCreateEvent.OnFullNameChanged -> updateField { it.copy(fullName = event.value) }
            is OrderCreateEvent.OnAddressChanged -> updateField { it.copy(address = event.value) }
            is OrderCreateEvent.OnPhoneChanged -> updateField { it.copy(phone = event.value) }
            is OrderCreateEvent.OnCommentChanged -> updateField { it.copy(comment = event.value) }
            is OrderCreateEvent.OnDateOrderChanged -> updateField { it.copy(dateOrder = event.value) }
            is OrderCreateEvent.OnFrontDoorChanged ->
                updateField { it.copy(frontDoorQuantity = event.value.filter { c -> c.isDigit() }) }
            is OrderCreateEvent.OnInDoorChanged ->
                updateField { it.copy(inDoorQuantity = event.value.filter { c -> c.isDigit() }) }

            OrderCreateEvent.LoadAvailability -> loadAvailability()
            OrderCreateEvent.SubmitOrder -> submitOrder()
            OrderCreateEvent.DismissError -> _state.update { it.copy(error = null) }
            OrderCreateEvent.ResetOrderCreated -> _state.update { it.copy(isOrderCreated = false) }
        }
    }

    private fun updateField(update: (OrderCreateState) -> OrderCreateState) {
        _state.update(update)
    }

    private fun loadAvailability(page: Int = 0, size: Int = 100) {
        viewModelScope.launch {
            if (page == 0) {
                _state.update { it.copy(isLoading = true, error = null) }
            }

            repository.getAvailabilityDates(page, size)
                .onSuccess { availabilityPage ->
                    _state.update { currentState ->
                        if (page == 0) {
                            currentState.copy(availabilityPage = availabilityPage, isLoading = false)
                        } else {
                            val currentContent = currentState.availabilityPage?.content ?: emptyList()
                            val mergedPage = currentState.availabilityPage?.copy(
                                content = currentContent + availabilityPage.content,
                                currentPage = availabilityPage.currentPage
                            )
                            currentState.copy(availabilityPage = mergedPage, isLoading = false)
                        }
                    }
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = "Ошибка загрузки дат: ${error.localizedMessage}"
                        )
                    }
                }
        }
    }

    private fun submitOrder() {
        val currentState = _state.value
        if (!currentState.isFormValid) {
            _state.update { it.copy(error = "Заполните все обязательные поля") }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            val request = OrderCreateRequest(
                fullName = currentState.fullName,
                address = currentState.address,
                phone = currentState.phone,
                messageSeller = currentState.comment,
                dateOrder = currentState.dateOrder,
                frontDoorQuantity = currentState.frontDoorQuantity.toIntOrNull() ?: 0,
                inDoorQuantity = currentState.inDoorQuantity.toIntOrNull() ?: 0
            )

            repository.createOrder(request)
                .onSuccess {
                    _state.update { it.copy(isLoading = false, isOrderCreated = true) }
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = "Ошибка создания заказа: ${error.localizedMessage}"
                        )
                    }
                }
        }
    }
}