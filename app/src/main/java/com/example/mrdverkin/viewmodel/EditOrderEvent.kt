package com.example.mrdverkin.viewmodel

sealed class EditOrderEvent {
    data class OnFullNameChanged(val value: String) : EditOrderEvent()
    data class OnPhoneChanged(val value: String) : EditOrderEvent()
    data class OnAddressChanged(val value: String) : EditOrderEvent()
    data class OnDateOrderChanged(val value: String) : EditOrderEvent()
    data class OnFrontDoorChanged(val value: String) : EditOrderEvent()
    data class OnInDoorChanged(val value: String) : EditOrderEvent()
    data class OnMessageSellerChanged(val value: String) : EditOrderEvent()
    data class OnInstallerNameChanged(val value: String) : EditOrderEvent()
    data class OnMessageMainInstallerChanged(val value: String) : EditOrderEvent()

    object ToggleCalendar : EditOrderEvent()
    object ToggleInstallersDropdown : EditOrderEvent()
    object SubmitOrder : EditOrderEvent()

    object DismissError : EditOrderEvent()
    object ResetSaved : EditOrderEvent()

    object LoadAvailability : EditOrderEvent()
}