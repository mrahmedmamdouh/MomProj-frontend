package com.evelolvetech.momproj.shared.extensions

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.evelolvetech.momproj.shared.design.text.DeferredText
import com.evelolvetech.momproj.shared.localization.getAndroidStringResourceId

@Composable
fun DeferredText.resolve(): String {
    return when (this) {
        is DeferredText.Resource -> {
            val resourceId = getAndroidStringResourceId(key)
            stringResource(resourceId)
        }
        is DeferredText.Text -> text
        is DeferredText.Formatted -> {
            val resourceId = getAndroidStringResourceId(key)
            stringResource(resourceId, *args.toTypedArray())
        }
    }
}
