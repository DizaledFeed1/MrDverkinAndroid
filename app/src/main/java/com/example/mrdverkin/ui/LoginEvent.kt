package com.example.mrdverkin.ui

sealed class LoginEvent {
    data class UsernameChanged(val value: String) : LoginEvent()
    data class PasswordChanged(val value: String) : LoginEvent()
    data class RememberMeChanged(val value: Boolean) : LoginEvent()
    object LoginClicked : LoginEvent()
}
