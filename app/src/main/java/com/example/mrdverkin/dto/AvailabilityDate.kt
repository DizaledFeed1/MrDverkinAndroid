package com.example.mrdverkin.dto

data class AvailabilityDate(
    val date: String,
    val frontDoorQuantity: Int,
    val inDoorQuantity: Int
)

data class AvailabilityResponse(
    val availabilityList: List<AvailabilityDate>
)
