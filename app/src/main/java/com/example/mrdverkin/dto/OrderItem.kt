package com.example.mrdverkin.dto

data class OrderItem(
    val id: Int,
    val fullName: String,
    val address: String,
    val phone: String,
    val dateOrder: String?,
    val frontDoorQuantity: Int,
    val inDoorQuantity: Int,
    val installerName: String?,
    val messageSeller: String,
    val userName: String
)

data class OrderResponse(
    val totalPages: Int,
    val orders: List<OrderItem>
)
