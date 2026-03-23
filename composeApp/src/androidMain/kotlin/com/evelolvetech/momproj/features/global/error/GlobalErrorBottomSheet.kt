package com.evelolvetech.momproj.features.global.error

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import com.evelolvetech.momproj.shared.extensions.resolve
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.evelolvetech.momproj.shared.error.presentation.GlobalErrorEffect.RetryRequested
import com.evelolvetech.momproj.shared.error.presentation.GlobalErrorEvent.DismissClicked
import com.evelolvetech.momproj.shared.error.presentation.GlobalErrorEvent.RetryClicked
import com.evelolvetech.momproj.shared.error.presentation.GlobalErrorEvent.ShowError
import com.evelolvetech.momproj.shared.error.presentation.GlobalErrorViewModel
import shared.error.domain.ErrorCode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlobalErrorBottomSheet(
    modifier: Modifier = Modifier,
    viewModel: GlobalErrorViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel.effect) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is RetryRequested -> {
                    runCatching {
                        effect.retryContext.operation()
                    }.onFailure { error ->
                        viewModel.handleEvent(
                            ShowError(
                                errorCode = ErrorCode.SYS_001.code
                            )
                        )
                    }
                }
            }
        }
    }

    if (uiState.isVisible) {
        ModalBottomSheet(
            onDismissRequest = {
                viewModel.handleEvent(DismissClicked)
            },
            modifier = modifier
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Icon(
                    imageVector = uiState.icon.resolve(),
                    contentDescription = null,
                    tint = uiState.iconColor.resolve(MaterialTheme.colorScheme),
                    modifier = Modifier.size(48.dp)
                )

                Text(
                    text = uiState.title.resolve(),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.error
                )

                Text(
                    text = uiState.message.resolve(),
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        viewModel.handleEvent(DismissClicked)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    )
                ) {
                    Text(uiState.dismissButtonText.resolve())
                }

                if (uiState.isRetriable) {
                    Button(
                        onClick = {
                            viewModel.handleEvent(RetryClicked)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(uiState.retryButtonText.resolve())
                    }
                }
            }
        }
    }
}