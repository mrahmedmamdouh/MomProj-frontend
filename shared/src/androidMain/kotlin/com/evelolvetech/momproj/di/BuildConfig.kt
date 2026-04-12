package com.evelolvetech.momproj.di

actual object BuildConfig {
    actual val IS_DEBUG = true
    actual val API_BASE_URL: String = System.getProperty("API_BASE_URL") ?: "https://momprojbackend.onrender.com"
    actual val IMAGE_BASE_URL: String = System.getProperty("IMAGE_BASE_URL") ?: "https://momprojbackend.onrender.com/uploads/profiles"
}
