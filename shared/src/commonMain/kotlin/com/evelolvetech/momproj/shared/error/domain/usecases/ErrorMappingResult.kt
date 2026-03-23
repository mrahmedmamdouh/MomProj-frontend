package com.evelolvetech.momproj.shared.error.domain.usecases

import shared.error.domain.ErrorCategory
import com.evelolvetech.momproj.shared.design.color.DeferredColor
import com.evelolvetech.momproj.shared.design.icon.DeferredIcon
import com.evelolvetech.momproj.shared.design.text.DeferredText

data class ErrorMappingResult(
    val category: ErrorCategory,
    val title: DeferredText,
    val message: DeferredText,
    val icon: DeferredIcon,
    val iconColor: DeferredColor,
    val isRetriable: Boolean
)