package com.evelolvetech.momproj.features.mom.dashboard.navigation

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
import org.koin.compose.koinInject
import com.evelolvetech.momproj.features.mom.dashboard.presentation.MomDashboardUiState
import com.evelolvetech.momproj.features.mom.dashboard.presentation.MomDashboardEvent
import com.evelolvetech.momproj.features.mom.dashboard.screens.MomHomeScreen
import com.evelolvetech.momproj.features.mom.store.StoreScreen
import com.evelolvetech.momproj.features.mom.cart.CartScreen
import com.evelolvetech.momproj.features.mom.sessions.SessionsScreen
import com.evelolvetech.momproj.features.mom.persona.PersonaScreen
import com.evelolvetech.momproj.features.shared.more.presentation.MoreEvent
import com.evelolvetech.momproj.features.shared.more.presentation.MoreEffect
import com.evelolvetech.momproj.features.shared.more.presentation.MoreViewModel
import com.evelolvetech.momproj.features.global.language.LanguageSelectionBottomSheet
import com.evelolvetech.momproj.features.more.MoreScreen

sealed class MomDashboardDestination(val route: String) {
    data object Home : MomDashboardDestination("mom_home")
    data object Store : MomDashboardDestination("mom_store")
    data object Cart : MomDashboardDestination("mom_cart")
    data object Sessions : MomDashboardDestination("mom_sessions")
    data object Persona : MomDashboardDestination("mom_persona")
    data object More : MomDashboardDestination("mom_more")
}

@Composable
fun MomDashboardNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    startDestination: String = MomDashboardDestination.Home.route,
    uiState: MomDashboardUiState,
    onEvent: (MomDashboardEvent) -> Unit,
    onNavigateToProfile: () -> Unit = {},
    onNavigateToContactUs: () -> Unit = {},
    onNavigateToLiveSession: (sessionId: String) -> Unit = {}
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(MomDashboardDestination.Home.route) {
            MomHomeScreen(
                greetingMessage = uiState.greetingMessage,
                fullName = uiState.fullName,
                userInitials = uiState.userInitials,
                profileImageUrl = uiState.profileImageUrl,
                onProfileClick = { onEvent(MomDashboardEvent.NavigateToProfile) }
            )
        }
        
        composable(MomDashboardDestination.Store.route) {
            StoreScreen()
        }
        
        composable(MomDashboardDestination.Cart.route) {
            CartScreen()
        }

        composable(MomDashboardDestination.Sessions.route) {
            SessionsScreen(onNavigateToLiveSession = onNavigateToLiveSession)
        }

        composable(MomDashboardDestination.Persona.route) {
            PersonaScreen()
        }
        
        composable(MomDashboardDestination.More.route) {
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
                userName = uiState.fullName,
                userEmail = uiState.email,
                currentLanguage = moreUiState.currentLanguage,
                onProfileClick = { onEvent(MomDashboardEvent.NavigateToProfile) },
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
                    onEvent(MomDashboardEvent.Logout)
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