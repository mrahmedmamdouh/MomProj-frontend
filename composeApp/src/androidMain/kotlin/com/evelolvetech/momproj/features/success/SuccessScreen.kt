package com.evelolvetech.momproj.features.success

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.evelolvetech.momproj.R
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.evelolvetech.momproj.presentation.contracts.SuccessEffect
import com.evelolvetech.momproj.presentation.contracts.SuccessEvent
import com.evelolvetech.momproj.presentation.viewmodels.SuccessViewModel

@Composable
fun SuccessScreen(
    viewModel: SuccessViewModel,
    onNavigateToHome: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel.effect) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is SuccessEffect.NavigateToHome -> onNavigateToHome()
                is SuccessEffect.ShowCelebration -> {
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (state.isShowingCelebration) {
            Text(
                text = "🎉",
                fontSize = 72.sp,
                modifier = Modifier.padding(bottom = 16.dp)
            )
        } else {
            Text(
                text = "✅",
                fontSize = 72.sp,
                modifier = Modifier.padding(bottom = 16.dp)
            )
        }

        Text(
            text = state.successMessage,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Text(
            text = stringResource(R.string.success_welcome_message),
            fontSize = 16.sp,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        Button(
            onClick = { viewModel.handleEvent(SuccessEvent.ContinueToHome) },
            modifier = Modifier.fillMaxWidth(),
            enabled = state.canNavigateToHome
        ) {
            Text(stringResource(R.string.success_continue_button))
        }
    }
}
