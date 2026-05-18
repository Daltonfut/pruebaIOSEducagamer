package com.example.educagamermultiplatform.registration

data class RegisterState(
    val email: String = "",
    val password: String = "",
    val username: String = "",
    val phone: String = "",
    val dni: String = "",
    val role: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)