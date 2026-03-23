package com.evelolvetech.momproj.presentation.base

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.flow.Flow

@Composable
fun <T : Effect> HandleEffects(
    effectFlow: Flow<T>,
    onEffect: suspend (T) -> Unit
) {
    LaunchedEffect(effectFlow) {
        effectFlow.collect { effect ->
            onEffect(effect)
        }
    }
}
