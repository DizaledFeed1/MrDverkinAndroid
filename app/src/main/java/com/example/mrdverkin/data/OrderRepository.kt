package com.example.mrdverkin.data

import com.example.mrdverkin.dto.OrderItem

interface OrderRepository {
    suspend fun getOrders(page: Int): Result<OrderPage>
    suspend fun deleteOrder(orderId: Int): Result<Unit>
}
data class OrderPage(
    val orders: List<OrderItem>,
    val totalPages: Int
)


