package io.buszi.doughlab

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
