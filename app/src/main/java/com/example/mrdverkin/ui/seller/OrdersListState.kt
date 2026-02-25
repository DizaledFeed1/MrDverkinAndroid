package com.example.mrdverkin.ui.seller

import com.example.mrdverkin.dto.OrderItem

data class OrdersListState(
    val orders: List<OrderItem> = emptyList(),
    val page: Int = 0,
    val totalPages: Int = 1,
    val isLoading: Boolean = false,
    val error: String? = null
)
