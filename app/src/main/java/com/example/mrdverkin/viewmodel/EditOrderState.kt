package com.example.mrdverkin.viewmodel

import com.example.mrdverkin.dto.AvailabilityDate
import com.example.mrdverkin.dto.AvailabilityPage
import com.example.mrdverkin.dto.InstallersDto
import com.example.mrdverkin.dto.OrderItem

data class EditOrderState(
    val orderId: Int = 0,
    val order: OrderItem? = null,
    val fullName: String = "",
    val phone: String = "",
    val address: String = "",
    val dateOrder: String = "",
    val frontDoorQuantity: Int = 0,
    val inDoorQuantity: Int = 0,
    val messageSeller: String = "",
    val installerName: String = "",
    val messageMainInstaller: String = "",
    val installers: List<InstallersDto> = emptyList(),
    val isSeller: Boolean = false,
    val isLoading: Boolean = false,
    val isSaved: Boolean = false,
    val error: String? = null,
    val showCalendar: Boolean = false,
    val installersExpanded: Boolean = false,

    val availabilityPage: AvailabilityPage? = null
) {
    val availabilityDates: List<AvailabilityDate>
        get() = availabilityPage?.content ?: emptyList()

    val isFormValid: Boolean
        get() = fullName.isNotBlank() && phone.isNotBlank() && address.isNotBlank()
}