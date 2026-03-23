package com.evelolvetech.momproj.shared.utils

import android.util.Log

actual fun platformLog(level: String, message: String) {
    try {
        val tag = "MomProj"
        when (level) {
            "ERROR" -> Log.e(tag, message)
            "WARNING" -> Log.w(tag, message)
            "INFO" -> Log.i(tag, message)
            "DEBUG" -> Log.d(tag, message)
            else -> Log.d(tag, message)
        }
    } catch (e: RuntimeException) {
        println("[$level] $message")
    }
}
