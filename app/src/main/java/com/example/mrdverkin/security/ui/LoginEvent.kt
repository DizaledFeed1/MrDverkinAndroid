package com.example.mrdverkin.security.ui

sealed class LoginEvent {
    data class UsernameChanged(val value: String) : LoginEvent()
    data class PasswordChanged(val value: String) : LoginEvent()
    data class RememberMeChanged(val value: Boolean) : LoginEvent()
    object LoginClicked : LoginEvent()
}
