package com.evelolvetech.momproj.shared.extensions

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.core.graphics.toColorInt
import com.evelolvetech.momproj.shared.design.color.DeferredColor
import com.evelolvetech.momproj.shared.localization.getAndroidColor

@Composable
fun DeferredColor.resolve(colorScheme: ColorScheme): Color {
    return when (this) {
        is DeferredColor.Resource -> getAndroidColor(name, colorScheme)
        is DeferredColor.Hex -> {
            Color(value.toColorInt())
        }
        is DeferredColor.ARGB -> {
            Color(red / 255f, green / 255f, blue / 255f, alpha / 255f)
        }
    }
}
