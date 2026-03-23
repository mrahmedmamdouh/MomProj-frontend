package com.evelolvetech.momproj

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform