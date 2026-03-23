package com.evelolvetech.momproj.features.doctor.dashboard

import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import com.evelolvetech.momproj.shared.theme.MomProjIcons

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import com.evelolvetech.momproj.R
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.evelolvetech.momproj.features.doctor.dashboard.presentation.DoctorDashboardUiState
import com.evelolvetech.momproj.features.doctor.dashboard.presentation.DoctorDashboardEvent
import com.evelolvetech.momproj.features.doctor.dashboard.presentation.DoctorDashboardEffect
import com.evelolvetech.momproj.features.doctor.dashboard.presentation.DoctorDashboardViewModel
import com.evelolvetech.momproj.features.doctor.dashboard.presentation.DoctorDashboardTab
import com.evelolvetech.momproj.features.doctor.dashboard.navigation.DoctorDashboardNavHost
import com.evelolvetech.momproj.features.doctor.dashboard.navigation.DoctorDashboardDestination
import com.evelolvetech.momproj.shared.components.BottomBarItem
import com.evelolvetech.momproj.shared.components.StandardBottomBar
import com.evelolvetech.momproj.presentation.components.BottomBarItemType
import org.koin.compose.koinInject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DoctorDashboardScreen(
    onNavigateToLogin: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {},
    onNavigateToContactUs: () -> Unit = {},
    onNavigateToLiveSession: (sessionId: String) -> Unit = {},
    viewModel: DoctorDashboardViewModel = koinInject()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    LaunchedEffect(viewModel.effect) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is DoctorDashboardEffect.NavigateToLogin -> onNavigateToLogin()
                is DoctorDashboardEffect.NavigateToProfile -> onNavigateToProfile()
                is DoctorDashboardEffect.NavigateToMore -> {
                    viewModel.handleEvent(DoctorDashboardEvent.TabSelected(DoctorDashboardTab.MORE))
                    navController.navigate(DoctorDashboardDestination.More.route)
                }
                is DoctorDashboardEffect.NavigateToSessions -> {
                    viewModel.handleEvent(DoctorDashboardEvent.TabSelected(DoctorDashboardTab.SESSIONS))
                    navController.navigate(DoctorDashboardDestination.Sessions.route)
                }
            }
        }
    }

    if (uiState.isLoading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    } else if (uiState.isAuthorizationChecked) {
        if (uiState.isAuthorized) {
            Scaffold(
                bottomBar = {
                    val items = uiState.bottomBarState.items.map { itemType ->
                        BottomBarItem(
                            id = itemType.name.lowercase(),
                            icon = when (itemType) {
                                BottomBarItemType.HOME -> MomProjIcons.home
                                BottomBarItemType.SESSIONS -> MomProjIcons.heart
                                BottomBarItemType.MORE -> MomProjIcons.more
                                else -> MomProjIcons.home
                            },
                            label = when (itemType) {
                                BottomBarItemType.HOME -> stringResource(R.string.nav_home)
                                BottomBarItemType.SESSIONS -> "Sessions"
                                BottomBarItemType.MORE -> stringResource(R.string.nav_more)
                                else -> stringResource(R.string.nav_home)
                            },
                            onClick = {
                                viewModel.handleEvent(DoctorDashboardEvent.BottomBarItemSelected(itemType))
                                val destination = when (itemType) {
                                    BottomBarItemType.HOME -> DoctorDashboardDestination.Home.route
                                    BottomBarItemType.SESSIONS -> DoctorDashboardDestination.Sessions.route
                                    BottomBarItemType.MORE -> DoctorDashboardDestination.More.route
                                    else -> DoctorDashboardDestination.Home.route
                                }
                                navController.navigate(destination) {
                                    popUpTo(navController.graph.startDestinationId) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                    val selectedItemFromRoute = when (currentRoute) {
                        DoctorDashboardDestination.Home.route -> BottomBarItemType.HOME
                        DoctorDashboardDestination.Sessions.route -> BottomBarItemType.SESSIONS
                        DoctorDashboardDestination.More.route -> BottomBarItemType.MORE
                        else -> null
                    }
                    val selectedIndex = selectedItemFromRoute?.let {
                        uiState.bottomBarState.items.indexOf(it)
                    } ?: uiState.bottomBarState.items.indexOf(uiState.bottomBarState.selected)
                    StandardBottomBar(modifier = Modifier, items = items, selectedIndex = selectedIndex)
                }
            ) { paddingValues ->
                LaunchedEffect(currentRoute) {
                    when (currentRoute) {
                        DoctorDashboardDestination.Home.route -> viewModel.handleEvent(
                            DoctorDashboardEvent.TabSelected(DoctorDashboardTab.HOME)
                        )
                        DoctorDashboardDestination.More.route -> viewModel.handleEvent(
                            DoctorDashboardEvent.TabSelected(DoctorDashboardTab.MORE)
                        )
                    }
                }
                DoctorDashboardNavHost(
                    navController = navController,
                    uiState = uiState,
                    onEvent = viewModel::handleEvent,
                    onNavigateToProfile = onNavigateToProfile,
                    onNavigateToContactUs = onNavigateToContactUs,
                    onNavigateToLiveSession = onNavigateToLiveSession,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                )
            }
        } else {
            DoctorWaitingApprovalScreen(
                onLogout = { viewModel.handleEvent(DoctorDashboardEvent.Logout) },
                onRefresh = { viewModel.handleEvent(DoctorDashboardEvent.RefreshAuthorizationFromBackend) }
            )
        }
    }
}



@Composable
private fun DoctorWaitingApprovalScreen(
    onLogout: () -> Unit,
    onRefresh: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "waiting_animation")
    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = MomProjIcons.time,
            contentDescription = stringResource(R.string.cd_waiting_image),
            modifier = Modifier
                .size(80.dp)
                .rotate(rotationAngle),
            tint = MaterialTheme.colorScheme.primary
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = stringResource(R.string.doctor_waiting_admin_approval),
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Bold
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = stringResource(R.string.doctor_pending_approval_message),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Button(
            onClick = onRefresh,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.refresh_status_button))
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        OutlinedButton(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.common_logout_button))
        }
    }
}