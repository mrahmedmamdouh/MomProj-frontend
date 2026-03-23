package com.evelolvetech.momproj.shared.extensions

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.evelolvetech.momproj.shared.localization.getAndroidStringResourceId
import shared.localization.LocalizedString

@Composable
fun LocalizedString.resolve(): String {
    val resourceId = getAndroidStringResourceId(this.key)
    return stringResource(resourceId)
}
