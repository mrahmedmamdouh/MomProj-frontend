package com.evelolvetech.momproj.features.doctor.dashboard.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import android.app.Activity
import com.evelolvetech.momproj.features.doctor.dashboard.presentation.DoctorDashboardUiState
import com.evelolvetech.momproj.features.doctor.dashboard.presentation.DoctorDashboardEvent
import com.evelolvetech.momproj.features.doctor.dashboard.screens.DoctorHomeScreen
import com.evelolvetech.momproj.features.doctor.dashboard.screens.DoctorWaitingScreen
import com.evelolvetech.momproj.features.doctor.sessions.DoctorSessionsScreen
import org.koin.compose.koinInject
import com.evelolvetech.momproj.features.more.MoreScreen
import com.evelolvetech.momproj.features.shared.more.presentation.MoreViewModel
import com.evelolvetech.momproj.features.shared.more.presentation.MoreEvent
import com.evelolvetech.momproj.features.shared.more.presentation.MoreEffect
import com.evelolvetech.momproj.features.global.language.LanguageSelectionBottomSheet

sealed class DoctorDashboardDestination(val route: String) {
    data object Home : DoctorDashboardDestination("doctor_home")
    data object Sessions : DoctorDashboardDestination("doctor_sessions")
    data object More : DoctorDashboardDestination("doctor_more")
}

@Composable
fun DoctorDashboardNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    startDestination: String = DoctorDashboardDestination.Home.route,
    uiState: DoctorDashboardUiState,
    onEvent: (DoctorDashboardEvent) -> Unit,
    onNavigateToProfile: () -> Unit = {},
    onNavigateToContactUs: () -> Unit = {},
    onNavigateToLiveSession: (sessionId: String) -> Unit = {}
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(DoctorDashboardDestination.Home.route) {
            if (uiState.isAuthorized) {
                DoctorHomeScreen(
                    greetingMessage = uiState.greetingMessage,
                    fullName = uiState.doctorName,
                    userInitials = uiState.userInitials,
                    profileImageUrl = uiState.profileImageUrl,
                    onProfileClick = { onEvent(DoctorDashboardEvent.NavigateToProfile) }
                )
            } else {
                DoctorWaitingScreen(
                    onLogoutClick = { 
                        onEvent(DoctorDashboardEvent.Logout)
                    }
                )
            }
        }
        
        composable(DoctorDashboardDestination.Sessions.route) {
            DoctorSessionsScreen(onNavigateToLiveSession = onNavigateToLiveSession)
        }

        composable(DoctorDashboardDestination.More.route) {
            val moreViewModel: MoreViewModel = koinInject()
            val moreUiState by moreViewModel.uiState.collectAsStateWithLifecycle()
            val context = LocalContext.current
            LaunchedEffect(moreViewModel) {
                moreViewModel.effect.collect { effect ->
                    when (effect) {
                        is MoreEffect.LanguageChanged -> {
                            (context as? Activity)?.recreate()
                        }
                    }
                }
            }

            MoreScreen(
                userName = uiState.doctorName,
                userEmail = uiState.email,
                currentLanguage = moreUiState.currentLanguage,
                onProfileClick = { onEvent(DoctorDashboardEvent.NavigateToProfile) },
                onLanguageSettingsClick = {
                    moreViewModel.handleEvent(MoreEvent.ShowLanguageSelector)
                },
                onContactUsClick = onNavigateToContactUs,
                onAboutClick = {
                },
                onPrivacyPolicyClick = {
                },
                onTermsOfServiceClick = {
                },
                onLogoutClick = {
                    onEvent(DoctorDashboardEvent.Logout)
                }
            )

            if (moreUiState.showLanguageSelector) {
                LanguageSelectionBottomSheet(
                    currentLanguage = moreUiState.currentLanguage,
                    onLanguageSelected = { languageCode ->
                        moreViewModel.handleEvent(MoreEvent.LanguageChanged(languageCode))
                    },
                    onDismiss = {
                        moreViewModel.handleEvent(MoreEvent.HideLanguageSelector)
                    }
                )
            }
        }
    }
}