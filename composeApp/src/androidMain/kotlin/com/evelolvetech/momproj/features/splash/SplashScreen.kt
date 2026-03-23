package com.evelolvetech.momproj.features.splash

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.res.stringResource
import com.evelolvetech.momproj.R
import com.evelolvetech.momproj.features.splash.presentation.SplashUiState

import androidx.compose.foundation.layout.*
import com.evelolvetech.momproj.shared.theme.MomProjIcons
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.evelolvetech.momproj.features.splash.presentation.SplashEffect
import com.evelolvetech.momproj.features.splash.presentation.SplashEvent
import com.evelolvetech.momproj.features.splash.presentation.SplashViewModel
import com.evelolvetech.momproj.shared.auth.domain.usecases.AuthSession
import org.koin.compose.koinInject

@Composable
fun SplashScreen(
    onNavigateToLogin: () -> Unit = {},
    onNavigateToMomDashboard: (AuthSession) -> Unit = {},
    onNavigateToDoctorDashboard: (AuthSession) -> Unit = {}
) {
    val viewModel: SplashViewModel = koinInject()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    
    LaunchedEffect(Unit) {
        viewModel.handleEvent(SplashEvent.Initialize)
    }
    
    LaunchedEffect(viewModel.effect) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is SplashEffect.NavigateToLogin -> onNavigateToLogin()
                is SplashEffect.NavigateToMomDashboard -> onNavigateToMomDashboard(effect.authSession)
                is SplashEffect.NavigateToDoctorDashboard -> onNavigateToDoctorDashboard(effect.authSession)
            }
        }
    }
    
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = MomProjIcons.heart,
                contentDescription = stringResource(R.string.cd_mom_care_logo),
                modifier = Modifier.size(120.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                text = stringResource(R.string.splash_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(40.dp))
            
            if (uiState.isLoading) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp)
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = stringResource(R.string.splash_initializing),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}