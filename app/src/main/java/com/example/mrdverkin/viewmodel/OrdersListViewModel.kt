package com.example.mrdverkin.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.mrdverkin.data.OrderRepository
import com.example.mrdverkin.ui.seller.OrdersListState
import kotlinx.coroutines.launch


class OrdersListViewModel(
    private val repository: OrderRepository
) : ViewModel() {

    var state by mutableStateOf(OrdersListState())
        private set

    init {
        loadOrders()
    }

    fun loadOrders() {
        viewModelScope.launch {
            state = state.copy(isLoading = true)

            repository.getOrders(state.page)
                .onSuccess {
                    state = state.copy(
                        orders = it.orders,
                        totalPages = it.totalPages,
                        isLoading = false
                    )
                }
                .onFailure {
                    state = state.copy(
                        error = it.message,
                        isLoading = false
                    )
                }
        }
    }

    fun nextPage() {
        if (state.page < state.totalPages - 1) {
            state = state.copy(page = state.page + 1)
            loadOrders()
        }
    }

    fun prevPage() {
        if (state.page > 0) {
            state = state.copy(page = state.page - 1)
            loadOrders()
        }
    }

    fun deleteOrder(id: Int) {
        viewModelScope.launch {
            repository.deleteOrder(id)
                .onSuccess { loadOrders() }
                .onFailure {
                    state = state.copy(error = it.message)
                }
        }
    }
}

class OrdersListViewModelFactory(
    private val repository: OrderRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(OrdersListViewModel::class.java)) {
            return OrdersListViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
