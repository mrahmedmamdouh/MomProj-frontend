package com.evelolvetech.momproj.di

expect object BuildConfig {
    val IS_DEBUG: Boolean
    val API_BASE_URL: String
    val IMAGE_BASE_URL: String
}
