package com.example.educagamermultiplatform.work
data class WorkState(
    val userName: String = "",
    val role: String = "user",
    val hasCheckedIn: Boolean = false,
    val hasCheckedOut: Boolean = false,
    val hasPaused: Boolean = false,
    val hasResumed: Boolean = false,
    val totalHoursWorked: Double = 0.0,
    val message: String = "",
    val totalFormattedTime: String = "",
    val isLoading: Boolean = false,
)

