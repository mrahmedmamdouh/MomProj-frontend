package com.evelolvetech.momproj.shared.utils

import platform.Foundation.NSLog

actual fun platformLog(level: String, message: String) {
    NSLog("$level: $message")
}
