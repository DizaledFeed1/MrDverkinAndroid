package com.example.mrdverkin.dto

data class AvailabilityPage(
    val content: List<AvailabilityDate>,
    val totalPages: Int,
    val totalElements: Long,
    val currentPage: Int,
    val pageSize: Int
)