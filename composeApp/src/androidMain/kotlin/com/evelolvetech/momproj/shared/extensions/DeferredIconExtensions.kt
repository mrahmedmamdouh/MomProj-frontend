package com.evelolvetech.momproj.shared.extensions

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import com.evelolvetech.momproj.shared.design.icon.DeferredIcon
import com.evelolvetech.momproj.shared.localization.getAndroidIconVector
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Help

@Composable
fun DeferredIcon.resolve(): ImageVector {
    return when (this) {
        is DeferredIcon.Resource -> getAndroidIconVector(name)
        is DeferredIcon.SystemIcon -> Icons.AutoMirrored.Default.Help
    }
}
