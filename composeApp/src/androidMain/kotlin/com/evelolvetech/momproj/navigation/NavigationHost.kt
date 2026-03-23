package com.evelolvetech.momproj.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.evelolvetech.momproj.features.auth.login.LoginScreen
import com.evelolvetech.momproj.features.auth.login.presentation.LoginViewModel
import com.evelolvetech.momproj.features.doctor.dashboard.DoctorDashboardScreen
import com.evelolvetech.momproj.features.doctor.profile.DoctorProfileScreen
import com.evelolvetech.momproj.features.doctor.register.DoctorRegistrationScreen
import com.evelolvetech.momproj.features.doctor.register.presentation.DoctorRegistrationViewModel
import com.evelolvetech.momproj.features.mom.cart.CartScreen
import com.evelolvetech.momproj.features.mom.dashboard.MomDashboardScreen
import com.evelolvetech.momproj.features.mom.profile.MomProfileScreen
import com.evelolvetech.momproj.features.mom.profile.presentation.MomProfileViewModel
import com.evelolvetech.momproj.features.mom.register.MomRegistrationScreen
import com.evelolvetech.momproj.features.mom.register.presentation.MomRegistrationViewModel
import com.evelolvetech.momproj.features.mom.store.StoreScreen
import com.evelolvetech.momproj.features.mom.sessions.SessionsScreen
import com.evelolvetech.momproj.features.mom.persona.PersonaScreen
import com.evelolvetech.momproj.features.mom.streaming.LiveSessionScreen
import com.evelolvetech.momproj.features.splash.SplashScreen
import com.evelolvetech.momproj.features.success.SuccessScreen
import com.evelolvetech.momproj.presentation.viewmodels.SuccessViewModel
import com.evelolvetech.momproj.shared.auth.presentation.AppState
import com.evelolvetech.momproj.shared.auth.presentation.AppStateManager
import org.koin.compose.koinInject

@Composable
fun NavigationHost(
    navController: NavHostController = rememberNavController()
) {
    val navigator = remember { Navigator(navController) }
    val appStateManager: AppStateManager = koinInject()
    val appState by appStateManager.appState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        appStateManager.checkAuthenticationState()
    }

    LaunchedEffect(appState) {
        when (val state = appState) {
            is AppState.AuthenticatedMom -> {
                val currentRoute = navController.currentBackStackEntry?.destination?.route
                if (currentRoute == Screen.Login::class.qualifiedName) {
                    navController.navigate(Screen.MomDashboard) {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            }

            is AppState.AuthenticatedDoctor -> {
                val currentRoute = navController.currentBackStackEntry?.destination?.route
                if (currentRoute == Screen.Login::class.qualifiedName) {
                    navController.navigate(Screen.DoctorDashboard) {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            }

            AppState.Unauthenticated -> {
                val currentRoute = navController.currentBackStackEntry?.destination?.route
                if (currentRoute != Screen.Login::class.qualifiedName) {
                    navController.navigate(Screen.Login) {
                        popUpTo(navController.graph.startDestinationId) { inclusive = true }
                    }
                }
            }

            AppState.Loading -> {
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = Screen.Splash
        ) {
            composable<Screen.Splash> {
                SplashScreen(
                    onNavigateToLogin = {
                        navController.navigate(Screen.Login) {
                            popUpTo<Screen.Splash> { inclusive = true }
                        }
                    },
                    onNavigateToMomDashboard = {
                        navController.navigate(Screen.MomDashboard) {
                            popUpTo(0) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                    onNavigateToDoctorDashboard = {
                        navController.navigate(Screen.DoctorDashboard) {
                            popUpTo(0) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }
            composable<Screen.Login> {
                val viewModel: LoginViewModel = koinInject()
                LoginScreen(
                    viewModel = viewModel,
                    onNavigateToMomRegistration = navigator::navigateToMomRegistration,
                    onNavigateToDoctorRegistration = navigator::navigateToDoctorRegistration,
                    onNavigateToMomDashboard = navigator::navigateToMomDashboard,
                    onNavigateToDoctorDashboard = navigator::navigateToDoctorDashboard
                )
            }

            composable<Screen.MomDashboard> {
                MomDashboardScreen(
                    onNavigateToLogin = {
                        navController.navigate(Screen.Login) {
                            popUpTo<Screen.MomDashboard> { inclusive = true }
                        }
                    },
                    onNavigateToProfile = {
                        navController.navigate(Screen.MomProfile)
                    },
                    onNavigateToStore = {
                        navController.navigate(Screen.Store)
                    },
                    onNavigateToCart = {
                        navController.navigate(Screen.Cart)
                    },
                    onNavigateToLiveSession = { sessionId ->
                        navController.navigate(Screen.LiveSession(sessionId = sessionId, isDoctor = false))
                    }
                )
            }

            composable<Screen.DoctorDashboard> {
                DoctorDashboardScreen(
                    onNavigateToLogin = {
                        navController.navigate(Screen.Login) {
                            popUpTo<Screen.DoctorDashboard> { inclusive = true }
                        }
                    },
                    onNavigateToProfile = {
                        navController.navigate(Screen.DoctorProfile)
                    },
                    onNavigateToLiveSession = { sessionId ->
                        navController.navigate(Screen.LiveSession(sessionId = sessionId, isDoctor = true))
                    }
                )
            }

            composable<Screen.MomProfile> {
                val viewModel: MomProfileViewModel = koinInject()
                MomProfileScreen(
                    viewModel = viewModel,
                    onNavigateBack = { navigator.popBack() }
                )
            }

            composable<Screen.DoctorProfile> {
                DoctorProfileScreen(
                    onNavigateBack = { navigator.popBack() }
                )
            }
            composable<Screen.MomRegistration> {
                val viewModel: MomRegistrationViewModel = koinInject()
                MomRegistrationScreen(
                    viewModel = viewModel,
                    onNavigateToSuccess = navigator::navigateToSuccess,
                    onNavigateToMomHome = navigator::navigateToMomDashboard
                )
            }

            composable<Screen.DoctorRegistration> {
                val viewModel: DoctorRegistrationViewModel = koinInject()
                DoctorRegistrationScreen(
                    viewModel = viewModel,
                    onNavigateToSuccess = navigator::navigateToSuccess,
                    onNavigateToDoctorHome = navigator::navigateToDoctorDashboard
                )
            }

            composable<Screen.Success> {
                val viewModel: SuccessViewModel = koinInject()
                SuccessScreen(
                    viewModel = viewModel,
                    onNavigateToHome = { navController.navigate(Screen.Login) }
                )
            }

            composable<Screen.Store> {
                StoreScreen()
            }

            composable<Screen.Cart> {
                CartScreen()
            }

            composable<Screen.Sessions> {
                SessionsScreen()
            }

            composable<Screen.Persona> {
                PersonaScreen()
            }

            composable<Screen.LiveSession> { backStackEntry ->
                val sessionId = backStackEntry.arguments?.getString("sessionId") ?: ""
                val isDoctor = backStackEntry.arguments?.getBoolean("isDoctor") ?: false
                LiveSessionScreen(
                    sessionId = sessionId,
                    isDoctor = isDoctor,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToAttendance = { sid ->
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}
