package com.evelolvetech.momproj.features.mom.dashboard

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import com.evelolvetech.momproj.shared.theme.MomProjIcons
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.evelolvetech.momproj.R
import com.evelolvetech.momproj.features.mom.dashboard.navigation.MomDashboardDestination
import com.evelolvetech.momproj.features.mom.dashboard.navigation.MomDashboardNavHost
import com.evelolvetech.momproj.features.mom.dashboard.presentation.MomDashboardEffect
import com.evelolvetech.momproj.features.mom.dashboard.presentation.MomDashboardEvent
import com.evelolvetech.momproj.features.mom.dashboard.presentation.MomDashboardTab
import com.evelolvetech.momproj.features.mom.dashboard.presentation.MomDashboardViewModel
import com.evelolvetech.momproj.presentation.components.BottomBarItemType.CART
import com.evelolvetech.momproj.presentation.components.BottomBarItemType.HOME
import com.evelolvetech.momproj.presentation.components.BottomBarItemType.SESSIONS
import com.evelolvetech.momproj.presentation.components.BottomBarItemType.MORE
import com.evelolvetech.momproj.presentation.components.BottomBarItemType.STORE
import com.evelolvetech.momproj.shared.components.BottomBarItem
import com.evelolvetech.momproj.shared.components.StandardBottomBar
import org.koin.compose.koinInject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MomDashboardScreen(
    onNavigateToLogin: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {},
    onNavigateToStore: () -> Unit = {},
    onNavigateToCart: () -> Unit = {},
    onNavigateToContactUs: () -> Unit = {},
    onNavigateToLiveSession: (sessionId: String) -> Unit = {},
    viewModel: MomDashboardViewModel = koinInject()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route



    LaunchedEffect(viewModel.effect) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is MomDashboardEffect.NavigateToLogin -> onNavigateToLogin()
                is MomDashboardEffect.NavigateToProfile -> onNavigateToProfile()
                is MomDashboardEffect.NavigateToStore -> {
                    viewModel.handleEvent(MomDashboardEvent.TabSelected(MomDashboardTab.STORE))
                    navController.navigate(MomDashboardDestination.Store.route)
                }

                is MomDashboardEffect.NavigateToCart -> {
                    viewModel.handleEvent(MomDashboardEvent.TabSelected(MomDashboardTab.CART))
                    navController.navigate(MomDashboardDestination.Cart.route)
                }

                is MomDashboardEffect.NavigateToMore -> {
                    viewModel.handleEvent(MomDashboardEvent.TabSelected(MomDashboardTab.MORE))
                    navController.navigate(MomDashboardDestination.More.route)
                }

                is MomDashboardEffect.NavigateToSessions -> {
                    viewModel.handleEvent(MomDashboardEvent.TabSelected(MomDashboardTab.SESSIONS))
                    navController.navigate(MomDashboardDestination.Sessions.route)
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.handleEvent(MomDashboardEvent.LoadProfile)
    }

    Scaffold(
        bottomBar = {
            val items = uiState.bottomBarState.items.map { itemType ->
                BottomBarItem(
                    id = itemType.name.lowercase(),
                    icon = when (itemType) {
                        HOME -> MomProjIcons.home
                        SESSIONS -> MomProjIcons.heart
                        STORE -> MomProjIcons.store
                        CART -> MomProjIcons.cart
                        MORE -> MomProjIcons.more
                    },
                    label = when (itemType) {
                        HOME -> stringResource(R.string.nav_home)
                        SESSIONS -> "Sessions"
                        STORE -> stringResource(R.string.nav_store)
                        CART -> stringResource(R.string.nav_cart)
                        MORE -> stringResource(R.string.nav_more)
                    },
                    onClick = {
                        viewModel.handleEvent(MomDashboardEvent.BottomBarItemSelected(itemType))
                        val destination = when (itemType) {
                            HOME -> MomDashboardDestination.Home.route
                            SESSIONS -> MomDashboardDestination.Sessions.route
                            STORE -> MomDashboardDestination.Store.route
                            CART -> MomDashboardDestination.Cart.route
                            MORE -> MomDashboardDestination.More.route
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
                MomDashboardDestination.Home.route -> HOME
                MomDashboardDestination.Sessions.route -> SESSIONS
                MomDashboardDestination.Store.route -> STORE
                MomDashboardDestination.Cart.route -> CART
                MomDashboardDestination.More.route -> MORE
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
                MomDashboardDestination.Home.route -> viewModel.handleEvent(
                    MomDashboardEvent.TabSelected(MomDashboardTab.HOME)
                )
                MomDashboardDestination.Sessions.route -> viewModel.handleEvent(
                    MomDashboardEvent.TabSelected(MomDashboardTab.SESSIONS)
                )
                MomDashboardDestination.Store.route -> viewModel.handleEvent(
                    MomDashboardEvent.TabSelected(MomDashboardTab.STORE)
                )
                MomDashboardDestination.Cart.route -> viewModel.handleEvent(
                    MomDashboardEvent.TabSelected(MomDashboardTab.CART)
                )
                MomDashboardDestination.More.route -> viewModel.handleEvent(
                    MomDashboardEvent.TabSelected(MomDashboardTab.MORE)
                )
            }
        }
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            MomDashboardNavHost(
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
    }
}

