package com.evelolvetech.momproj.di

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.toKString
import platform.posix.getenv

@OptIn(ExperimentalForeignApi::class)
actual object BuildConfig {
    actual val IS_DEBUG = true
    actual val API_BASE_URL: String by lazy {
        getenv("API_BASE_URL")?.toKString() ?: "https://momprojbackend.onrender.com"
    }
    actual val IMAGE_BASE_URL: String by lazy {
        getenv("IMAGE_BASE_URL")?.toKString() ?: "https://momprojbackend.onrender.com/uploads/profiles"
    }
}
