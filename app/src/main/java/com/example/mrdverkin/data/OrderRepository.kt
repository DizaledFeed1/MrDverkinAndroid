package com.example.mrdverkin.data

import com.example.mrdverkin.dto.AvailabilityPage
import com.example.mrdverkin.dto.InstallersDto
import com.example.mrdverkin.dto.OrderCreateRequest
import com.example.mrdverkin.dto.OrderItem

interface OrderRepository {
    suspend fun getOrders(page: Int): Result<OrderPage>
    suspend fun deleteOrder(orderId: Int): Result<Unit>
    suspend fun getAvailabilityDates(page: Int = 0, size: Int = 20): Result<AvailabilityPage>
    suspend fun createOrder(request: OrderCreateRequest): Result<Unit>
    suspend fun getOrderById(orderId: Int, session: String): Result<OrderItem>
    suspend fun updateOrder(orderId: Int, order: OrderItem, session: String): Result<Unit>
    suspend fun getInstallers(session: String): Result<List<InstallersDto>>
}
data class OrderPage(
    val orders: List<OrderItem>,
    val totalPages: Int
)


