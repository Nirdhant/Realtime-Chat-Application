package com.example.chat.presentation.auth

sealed interface AuthEvent{
    data class NameChanged(val name: String): AuthEvent
    data class EmailChanged(val email: String): AuthEvent
    data class PasswordChanged(val password: String): AuthEvent
    object OnErrorShow: AuthEvent
    object LoginInClick: AuthEvent
    object SignUpClick: AuthEvent
    object OnNavigate: AuthEvent
}
