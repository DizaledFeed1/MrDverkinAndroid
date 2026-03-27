package com.example.mrdverkin.data

import com.example.mrdverkin.dto.AvailabilityPage
import com.example.mrdverkin.dto.OrderCreateRequest
import com.example.mrdverkin.dto.OrderItem

interface OrderRepository {
    suspend fun getOrders(page: Int): Result<OrderPage>
    suspend fun deleteOrder(orderId: Int): Result<Unit>
    suspend fun getAvailabilityDates(page: Int = 0, size: Int = 20): Result<AvailabilityPage>
    suspend fun createOrder(request: OrderCreateRequest): Result<Unit>
}
data class OrderPage(
    val orders: List<OrderItem>,
    val totalPages: Int
)


