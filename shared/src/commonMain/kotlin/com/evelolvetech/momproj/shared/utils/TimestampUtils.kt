package com.evelolvetech.momproj.shared.utils

import kotlinx.datetime.Clock
import kotlinx.datetime.Instant

object TimestampUtils {
    fun generateTimestamp(): String {
        val now: Instant = Clock.System.now()
        return now.toString()
    }
}
