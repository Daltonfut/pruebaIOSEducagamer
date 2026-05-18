package com.example.educagamermultiplatform

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform