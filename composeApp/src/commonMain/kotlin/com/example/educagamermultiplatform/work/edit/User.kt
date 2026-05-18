package com.example.educagamermultiplatform.work.edit

data class User(
    val id: String = "",          // ID del documento en Firestore
    val username: String = "",
    val role: String = "",
    val dni: String = "",
    val email: String = "",
)