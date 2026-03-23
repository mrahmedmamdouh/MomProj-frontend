package com.evelolvetech.momproj.shared.utils

import com.evelolvetech.momproj.shared.design.text.DeferredText
import shared.localization.LocalizedString
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

object GreetingUtils {
    
    fun generateGreetingMessage(): DeferredText {
        val currentHour = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).hour
        val localizedString = when (currentHour) {
            in 5..11 -> LocalizedString.HOME_GOOD_MORNING
            in 12..16 -> LocalizedString.HOME_GOOD_AFTERNOON
            else -> LocalizedString.HOME_GOOD_EVENING
        }
        return DeferredText.resource(localizedString.key)
    }
    
    fun extractUserInitials(fullName: String): String {
        return fullName.split(" ")
            .take(2)
            .mapNotNull { it.firstOrNull()?.uppercaseChar() }
            .joinToString("")
    }
}