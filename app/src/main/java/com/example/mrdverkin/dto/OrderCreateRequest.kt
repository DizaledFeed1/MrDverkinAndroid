package com.example.mrdverkin.dto

data class OrderCreateRequest(
    val fullName: String,
    val address: String,
    val phone: String,
    val messageSeller: String,
    val dateOrder: String,
    val frontDoorQuantity: Int,
    val inDoorQuantity: Int
)