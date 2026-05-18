package com.example.educagamermultiplatform.work
data class WorkEntry(
    val date: String,
    val name: String,
    val entryTime: String,
    val exitTime: String,
    val pauseHistory: List<Pair<String?, String?>> = emptyList()
)


